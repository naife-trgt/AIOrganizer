package com.example.aiorganizer.services

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.io.File

object ImageTextAnalyzer {

    suspend fun extractTextFromImage(
        context: Context,
        file: File
    ): String {
        return try {
            val image = InputImage.fromFilePath(
                context,
                Uri.fromFile(file)
            )

            val recognizer = TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
            )

            val result = recognizer.process(image).await()

            result.text
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    fun isImageFile(file: File): Boolean {
        val extension = file.extension.lowercase()

        return extension in listOf(
            "jpg",
            "jpeg",
            "png",
            "webp"
        )
    }
}