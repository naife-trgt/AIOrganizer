package com.example.aiorganizer.data.ai

import java.io.File

object TextFileReader {

    fun readTextFile(
        file: File
    ): String {

        return try {

            file.readText()

        } catch (e: Exception) {
            ""
        }
    }
}