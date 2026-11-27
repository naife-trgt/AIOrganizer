package com.example.aiorganizer.data.ai

import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File

object DocxReader {

    fun extractText(file: File): String {
        return try {
            file.inputStream().use { input ->
                val document = XWPFDocument(input)

                val paragraphsText = document.paragraphs
                    .joinToString("\n") { it.text }

                val tablesText = document.tables
                    .flatMap { table ->
                        table.rows.flatMap { row ->
                            row.tableCells.map { cell -> cell.text }
                        }
                    }
                    .joinToString("\n")

                document.close()

                "$paragraphsText\n$tablesText".trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}