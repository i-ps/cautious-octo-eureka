package com.example.objectdetector

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class JsonManager(private val context: Context) {
    
    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    
    data class ObjectsList(
        val timestamp: String,
        val totalObjects: Int,
        val objects: List<ObjectInfo>
    )
    
    data class ObjectInfo(
        val name: String,
        val confidence: String,
        val detectedAt: String
    )
    
    fun saveObjectsToJson(detectedObjects: List<DetectedObject>): File {
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
            .format(Date())
        
        val objectInfoList = detectedObjects.map { obj ->
            ObjectInfo(
                name = obj.label,
                confidence = String.format("%.2f%%", obj.confidence * 100),
                detectedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                    .format(Date(obj.timestamp))
            )
        }
        
        val objectsList = ObjectsList(
            timestamp = timestamp,
            totalObjects = detectedObjects.size,
            objects = objectInfoList
        )
        
        val jsonString = gson.toJson(objectsList)
        
        // Save to file
        val directory = File(context.getExternalFilesDir(null), "ObjectDetector")
        if (!directory.exists()) {
            directory.mkdirs()
        }
        
        val file = File(directory, "objects_$timestamp.json")
        FileWriter(file).use { writer ->
            writer.write(jsonString)
        }
        
        return file
    }
    
    fun readJsonFile(file: File): ObjectsList? {
        return try {
            val jsonString = file.readText()
            gson.fromJson(jsonString, ObjectsList::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
