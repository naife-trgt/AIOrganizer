package com.example.aiorganizer.services

import java.io.File

object FileMover {

    fun moveFileToFolder(
        file: File,
        targetFolderPath: String
    ): Boolean {

        val targetFolder = File(targetFolderPath)

        if (!targetFolder.exists()) {
            targetFolder.mkdirs()
        }

        val targetFile = File(targetFolder, file.name)

        return try {
            file.copyTo(targetFile, overwrite = true)
            file.delete()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}