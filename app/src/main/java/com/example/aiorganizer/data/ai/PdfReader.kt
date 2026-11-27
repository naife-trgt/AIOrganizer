package com.example.aiorganizer.data.ai

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File

object PdfReader {

    fun extractText(
        context: Context,
        file: File
    ): String {

        return try {

            PDFBoxResourceLoader.init(context)

            val document = PDDocument.load(file)

            val text = PDFTextStripper().getText(document)

            document.close()

            text

        } catch (e: Exception) {
            ""
        }
    }
}