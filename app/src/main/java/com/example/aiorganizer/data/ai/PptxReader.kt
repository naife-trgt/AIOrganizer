package com.example.aiorganizer.data.ai

import org.apache.poi.xslf.usermodel.XMLSlideShow
import org.apache.poi.xslf.usermodel.XSLFGroupShape
import org.apache.poi.xslf.usermodel.XSLFShape
import org.apache.poi.xslf.usermodel.XSLFTable
import org.apache.poi.xslf.usermodel.XSLFTextShape
import java.io.File

object PptxReader {

    fun extractText(file: File): String {
        return try {
            file.inputStream().use { input ->
                val slideShow = XMLSlideShow(input)
                val result = StringBuilder()

                slideShow.slides.forEachIndexed { index, slide ->
                    result.append("Slayt ${index + 1}\n")

                    slide.shapes.forEach { shape ->
                        extractShapeText(shape, result)
                    }

                    result.append("\n")
                }

                slideShow.close()
                result.toString().trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    private fun extractShapeText(
        shape: XSLFShape,
        result: StringBuilder
    ) {
        when (shape) {

            is XSLFTextShape -> {
                val text = shape.text

                if (!text.isNullOrBlank()) {
                    result.append(text)
                        .append("\n")
                }
            }

            is XSLFTable -> {
                shape.rows.forEach { row ->
                    row.cells.forEach { cell ->
                        val text = cell.text

                        if (!text.isNullOrBlank()) {
                            result.append(text)
                                .append(" ")
                        }
                    }

                    result.append("\n")
                }
            }

            is XSLFGroupShape -> {
                shape.shapes.forEach { childShape ->
                    extractShapeText(childShape, result)
                }
            }
        }
    }
}