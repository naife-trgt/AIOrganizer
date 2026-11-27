package com.example.aiorganizer.services

import com.example.aiorganizer.data.model.UserFolder
import java.io.File
import java.text.Normalizer

/**
 * Match sonucu:
 *
 * folder -> bulunan klasör
 * score  -> eşleşme gücü
 */
data class MatchResult(
    val folder: UserFolder?,
    val score: Int
)

object FileMatcher {

    /**
     * Ana eşleştirme sistemi.
     *
     * Burada SADECE:
     * - dosya adı
     * - OCR text
     * - klasör adı
     * - klasör açıklaması
     *
     * kullanılır.
     *
     * AI burada YOK.
     * AI işlemleri artık tamamen SourcesScreen içinde.
     */
    fun matchFileToFolder(
        file: File,
        folders: List<UserFolder>,
        extraText: String = ""
    ): MatchResult {

        /**
         * Dosya adı normalize edilir.
         *
         * Örnek:
         * "Matematik_Final-2026"
         *
         * ->
         *
         * "matematik final 2026"
         */
        val fileNameText =
            normalizeText(file.nameWithoutExtension)

        /**
         * OCR text normalize edilir.
         *
         * Resimlerde:
         * ekran görüntüsü,
         * belge fotoğrafı vb.
         */
        val ocrText =
            normalizeText(extraText)

        var bestFolder: UserFolder? = null
        var bestScore = 0

        /**
         * Tüm klasörleri tek tek dolaşıyoruz.
         */
        folders.forEach { folder ->

            val folderName =
                normalizeText(folder.name)

            val folderDescription =
                normalizeText(folder.description)

            /**
             * Klasör adı + açıklamasından
             * keyword çıkarıyoruz.
             *
             * Örnek:
             *
             * "Matematik integral türev"
             *
             * ->
             *
             * matematik
             * integral
             * türev
             */
            val keywords =
                extractKeywords(
                    "$folderName $folderDescription"
                )

            var score = 0
            var matchedKeywordCount = 0

            /**
             * Keyword matching.
             */
            keywords.forEach { keyword ->

                /**
                 * Dosya adı keyword içeriyorsa:
                 *
                 * matematik_final.pdf
                 * ->
                 * matematik
                 */
                if (fileNameText.contains(keyword)) {
                    score += 15
                    matchedKeywordCount++
                }

                /**
                 * OCR text keyword içeriyorsa:
                 *
                 * resimde "fatura"
                 * yazısı olabilir.
                 */
                if (ocrText.contains(keyword)) {
                    score += 12
                    matchedKeywordCount++
                }
            }

            /**
             * Tam klasör adı dosya isminde geçiyorsa
             * ekstra güçlü skor veriyoruz.
             */
            if (fileNameText.contains(folderName)) {
                score += 25
            }

            /**
             * Tam klasör adı OCR text içinde geçiyorsa.
             */
            if (ocrText.contains(folderName)) {
                score += 20
            }

            /**
             * Çok keyword eşleşirse
             * bonus skor.
             */
            if (matchedKeywordCount >= 2) {
                score += 10
            }

            if (matchedKeywordCount >= 3) {
                score += 15
            }

            /**
             * En yüksek skor bulunursa
             * onu saklıyoruz.
             */
            if (score > bestScore) {
                bestScore = score
                bestFolder = folder
            }
        }

        /**
         * Eğer güçlü eşleşme varsa
         * direkt klasörü döndür.
         */
        return if (
            bestFolder != null &&
            bestScore >= 25
        ) {

            MatchResult(
                folder = bestFolder,
                score = bestScore
            )

        } else {

            /**
             * Güçlü eşleşme yoksa:
             *
             * folder = null
             *
             * Böylece SourcesScreen:
             * -> AI analizine geçecek.
             */
            MatchResult(
                folder = null,
                score = bestScore
            )
        }
    }

    /**
     * Keyword çıkarma sistemi.
     */
    private fun extractKeywords(
        text: String
    ): List<String> {

        return normalizeText(text)

            .replace(",", " ")
            .replace(";", " ")
            .replace(".", " ")
            .replace("_", " ")
            .replace("-", " ")
            .replace("/", " ")

            .split(" ")

            .map { it.trim() }

            /**
             * Çok kısa kelimeleri at.
             */
            .filter { it.length > 2 }

            /**
             * Gereksiz stop words temizliği.
             */
            .filterNot {
                it in listOf(
                    "ve",
                    "ile",
                    "icin",
                    "bir",
                    "bu",
                    "su",
                    "the",
                    "and",
                    "for"
                )
            }

            .distinct()
    }

    /**
     * Türkçe karakter + format normalize.
     */
    private fun normalizeText(
        text: String
    ): String {

        return Normalizer.normalize(
            text,
            Normalizer.Form.NFD
        )

            .replace("\\p{Mn}+".toRegex(), "")

            .lowercase()

            .replace("ı", "i")
            .replace("İ", "i")
            .replace("ö", "o")
            .replace("ü", "u")
            .replace("ş", "s")
            .replace("ğ", "g")
            .replace("ç", "c")

            .replace("_", " ")
            .replace("-", " ")

            .trim()
    }
}