package com.example.aiorganizer.services

import android.content.Context
import android.os.Environment
import com.example.aiorganizer.utils.AppPreferences
import java.io.File

object FileScanner {

    private val supportedExtensions = listOf(
        "pdf",
        "jpg", "jpeg", "png", "webp",
        "mp4", "mov", "avi", "mkv",
        "doc", "docx",
        "xls", "xlsx",
        "ppt", "pptx",
        "txt",
        "zip", "rar",
        "mp3", "wav", "m4a", "aac", "ogg", "amr", "opus", "3gp"
    )

    fun scanSources(
        context: Context,
        sourceNames: List<String>
    ): List<File> {

        val sourceFolders = sourceNames.flatMap { sourceName ->
            getSourceFolders(sourceName)
        }

        return sourceFolders
            .flatMap { folder ->
                scanFolder(context, folder)
            }
            .distinctBy { it.absolutePath }
    }

    private fun getSourceFolders(sourceName: String): List<File> {

        val root = Environment.getExternalStorageDirectory()

        return when (sourceName) {

            "Downloads" ->
                listOf(File(root, "Download"))

            "Documents" ->
                listOf(
                    Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOCUMENTS
                    )
                )

            "Screenshots" ->
                listOf(
                    File(root, "DCIM/Screenshots"),
                    File(root, "Pictures/Screenshots")
                )

            "Camera" ->
                listOf(File(root, "DCIM/Camera"))

            "WhatsApp Images" ->
                listOf(
                    File(
                        root,
                        "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Images"
                    )
                )

            "WhatsApp Documents" ->
                listOf(
                    File(
                        root,
                        "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Documents"
                    )
                )

            "Recordings" ->
                listOf(
                    File(root, "Recordings"),
                    File(root, "Music/Recordings"),
                    File(root, "Sounds"),
                    File(root, "MIUI/sound_recorder")
                )

            else -> emptyList()
        }
    }

    private fun scanFolder(
        context: Context,
        folder: File
    ): List<File> {

        if (!folder.exists()) {
            return emptyList()
        }

        val installTime = AppPreferences.getInstallTime(context)

        return folder
            .walkTopDown()
            .filter { file ->
                file.isFile &&
                        file.extension.lowercase() in supportedExtensions &&
                        file.lastModified() >= installTime
            }
            .toList()
    }
}