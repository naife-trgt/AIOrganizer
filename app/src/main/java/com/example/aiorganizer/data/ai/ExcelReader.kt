package com.example.aiorganizer.data.ai

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File

object ExcelReader {

    fun extractText(
        file: File
    ): String {

        return try {

            file.inputStream().use { input ->

                val workbook = XSSFWorkbook(input)

                val result = StringBuilder()

                workbook.forEach { sheet ->

                    result.append(sheet.sheetName)
                        .append("\n")

                    sheet.forEach { row ->

                        row.forEach { cell ->

                            result.append(
                                cell.toString()
                            ).append(" ")
                        }

                        result.append("\n")
                    }
                }

                workbook.close()

                result.toString()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}