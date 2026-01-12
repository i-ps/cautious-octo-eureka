package com.example.objectdetector

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import java.io.File

class ObjectDetectionManager(private val context: Context) {
    
    private val detector: ObjectDetector
    
    init {
        val options = ObjectDetectorOptions.Builder()
            .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
            .enableMultipleObjects()
            .enableClassification()
            .build()
        
        detector = ObjectDetection.getClient(options)
    }
    
    fun detectObjects(imageFile: File, callback: (List<DetectedObject>) -> Unit) {
        try {
            val image = InputImage.fromFilePath(context, Uri.fromFile(imageFile))
            
            detector.process(image)
                .addOnSuccessListener { results ->
                    val detectedObjects = mutableListOf<DetectedObject>()
                    
                    for (detectedObject in results) {
                        val labels = detectedObject.labels
                        
                        if (labels.isNotEmpty()) {
                            // Get the label with highest confidence
                            val topLabel = labels.maxByOrNull { it.confidence }
                            
                            if (topLabel != null && topLabel.confidence > 0.5f) {
                                detectedObjects.add(
                                    DetectedObject(
                                        label = topLabel.text,
                                        confidence = topLabel.confidence
                                    )
                                )
                            }
                        } else {
                            // If no classification, use generic "Object"
                            detectedObjects.add(
                                DetectedObject(
                                    label = "Unknown Object",
                                    confidence = 0.7f
                                )
                            )
                        }
                    }
                    
                    callback(detectedObjects)
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                    callback(emptyList())
                }
        } catch (e: Exception) {
            e.printStackTrace()
            callback(emptyList())
        }
    }
    
    fun close() {
        detector.close()
    }
}
