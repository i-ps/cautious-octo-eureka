package com.example.objectdetector

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.objectdetector.databinding.ActivityMainBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    
    private lateinit var objectDetectionManager: ObjectDetectionManager
    private lateinit var jsonManager: JsonManager
    private lateinit var qrCodeGenerator: QRCodeGenerator
    
    private val detectedObjects = mutableListOf<DetectedObject>()

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize managers
        objectDetectionManager = ObjectDetectionManager(this)
        jsonManager = JsonManager(this)
        qrCodeGenerator = QRCodeGenerator()

        // Check camera permissions
        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS
            )
        }

        // Set up button listeners
        binding.btnCapture.setOnClickListener {
            takePhoto()
        }

        binding.btnSaveAndGenerateQR.setOnClickListener {
            saveToJsonAndGenerateQR()
        }

        binding.btnClearList.setOnClickListener {
            clearDetectedObjects()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                showToast("Camera initialization failed: ${exc.message}")
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        val photoFile = File(
            externalMediaDirs.firstOrNull(),
            SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
                .format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    showToast("Photo capture failed: ${exc.message}")
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    showToast("Photo captured!")
                    processImage(photoFile)
                }
            }
        )
    }

    private fun processImage(imageFile: File) {
        objectDetectionManager.detectObjects(imageFile) { objects ->
            runOnUiThread {
                if (objects.isNotEmpty()) {
                    detectedObjects.addAll(objects)
                    updateUI()
                    showToast("Detected ${objects.size} objects")
                } else {
                    showToast("No objects detected")
                }
            }
        }
    }

    private fun updateUI() {
        val objectsList = detectedObjects.joinToString("\n") { obj ->
            "• ${obj.label} (${String.format("%.1f", obj.confidence * 100)}%)"
        }
        binding.tvDetectedObjects.text = "Detected Objects (${detectedObjects.size}):\n$objectsList"
    }

    private fun saveToJsonAndGenerateQR() {
        if (detectedObjects.isEmpty()) {
            showToast("No objects to save")
            return
        }

        // Save to JSON
        val jsonFile = jsonManager.saveObjectsToJson(detectedObjects)
        
        // Generate URL (in real app, you'd upload the JSON and get a URL)
        val jsonUrl = "file://${jsonFile.absolutePath}"
        
        // Generate QR code
        val qrBitmap = qrCodeGenerator.generateQRCode(jsonUrl, 512, 512)
        
        if (qrBitmap != null) {
            binding.ivQrCode.setImageBitmap(qrBitmap)
            binding.tvQrInfo.text = "QR Code generated!\nScan to access object list"
            showToast("Saved to JSON and generated QR code")
        } else {
            showToast("Failed to generate QR code")
        }
    }

    private fun clearDetectedObjects() {
        detectedObjects.clear()
        updateUI()
        binding.ivQrCode.setImageBitmap(null)
        binding.tvQrInfo.text = ""
        showToast("List cleared")
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera()
            } else {
                showToast("Permissions not granted by the user.")
                finish()
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        objectDetectionManager.close()
    }
}
