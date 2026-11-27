package com.example.aiorganizer.data.ai

import android.util.Base64
import com.example.aiorganizer.data.ai.openai.ContentItem
import com.example.aiorganizer.data.ai.openai.InputItem
import com.example.aiorganizer.data.ai.openai.OpenAIResponseRequest
import com.example.aiorganizer.data.ai.openai.OpenAIService
import com.example.aiorganizer.data.model.UserFolder
import java.io.File

object AIFileClassifier {

    // Mevcut klasörlerin arasından en iyi klasörü seçer.
    // PDF, TXT, DOCX, XLSX, PPTX gibi metne çevrilen tüm dosyalar bunu kullanır.
    suspend fun classifyPdfText(
        fileName: String,
        pdfText: String,
        folders: List<UserFolder>
    ): String? {
        if (pdfText.isBlank()) return null
        if (folders.isEmpty()) return null

        val foldersText = folders.joinToString("\n") {

            val parentInfo =
                folders.find { parent -> parent.id == it.parentId }
                    ?.let { parent ->
                        "Üst klasör: ${parent.name}"
                    } ?: "Ana klasör"

            """
    Klasör adı: ${it.name}
    $parentInfo
    Açıklama: ${it.description}
    """.trimIndent()
        }
        val prompt = """
Sen gelişmiş bir AI dosya organizasyon sistemisin.

Görevin:
Verilen dosyayı analiz ederek,
kullanıcının mevcut klasörleri arasından
EN UYGUN klasörü seçmek.

Karar verirken şunları birlikte değerlendir:
- Dosya adı
- Dosya içeriği
- Ana konu
- Anahtar kelimeler
- Teknik terimler
- Akademik alan
- Ders isimleri
- Yazılım teknolojileri
- Finans, eğitim, sağlık, yapay zeka gibi kategoriler
- Belge türü
- Metnin genel amacı

Dosya türü şunlardan biri olabilir:
- PDF
- TXT
- DOCX
- XLSX
- PPTX

Kullanıcının mevcut klasörleri:
$foldersText

Dosya adı:
$fileName

Dosya içeriği:
${pdfText.take(4000)}

Kurallar:
- Alt klasörler varsa ana klasör yerine en spesifik uygun alt klasörü seç.
- Sadece mevcut klasörlerden birinin adını döndür.
- Açıklama yazma.
- Cümle kurma.
- Markdown kullanma.
- Yeni klasör adı oluşturma.
- Mevcut klasör gerçekten semantik olarak uygunsa onu seç.
- Konular arasında güçlü anlam ilişkisi yoksa mevcut klasörü zorlama.
- Eğer dosya mevcut klasörlerle alakasızsa YENI_KLASOR_GEREKLI yaz.
- Türkçe içerikleri doğru analiz et.
- Dosya adı ile içerik çelişirse içeriğe öncelik ver.
- Çok genel düşünme, konuyu spesifik analiz et.
- Ders notları, teknik dökümanlar, sunumlar, faturalar, raporlar ve kişisel belgeleri ayırt et.
- Excel dosyalarında tablo/veri mantığını analiz et.
- PowerPoint dosyalarında sunum konusunu analiz et.
- Yazılım içeriklerinde teknoloji veya konu bazlı karar ver.
""".trimIndent()

        val aiText = sendTextPrompt(prompt, 50, 0.1)

        return folders.find {
            it.name.equals(aiText, ignoreCase = true)
        }?.name
    }

    // Mevcut klasörlerden uygun olan yoksa yeni klasör yolu önerir.
    // Artık tek klasör değil, gerekirse AnaKategori/AltKategori üretir.
    suspend fun suggestFolderNameForPdf(
        fileName: String,
        pdfText: String
    ): String? {
        if (pdfText.isBlank()) return null

        val prompt = """
Sen dosyalar için kısa, temiz ve anlamlı Türkçe klasör yolu öneren gelişmiş bir AI sistemisin.

Görevin:
Verilen dosya için en uygun yeni klasör yolunu üretmek.

Dosya adı:
$fileName

Dosya içeriği:
${pdfText.take(4000)}

Dosya türü şunlardan biri olabilir:
- PDF
- TXT
- DOCX
- XLSX
- PPTX

Kurallar:
- Sadece klasör yolunu yaz.
- Açıklama yazma.
- Cümle kurma.
- Markdown kullanma.
- Türkçe yaz.
- En fazla 2 seviyeli klasör yapısı kullan.
- Format şu şekilde olmalı:
  AnaKategori/AltKategori

Örnek cevaplar:
Dersler/Makine Öğrenmesi
Dersler/Doğal Dil İşleme
Yazılım/Kotlin
Yazılım/Android
Belgeler/Faturalar
Finans/Banka İşlemleri
Yemekler/Sebze Yemekleri
Yemekler/Et Yemekleri

Kategori seçme kuralları:
- Ders, okul, üniversite, sınav, ödev veya akademik içerikse Dersler/... formatını kullan.
- Yazılım, kod, programlama, Android, Kotlin, Java, Python gibi içerikse Yazılım/... formatını kullan.
- Fatura, kimlik, resmi belge, sözleşme gibi içerikse Belgeler/... formatını kullan.
- Para, banka, ödeme, gelir-gider, tablo veya finans verisi varsa Finans/... formatını kullan.
- Yemek, tarif, sebze, et, tatlı gibi içerikse Yemekler/... formatını kullan.
- Sunum dosyalarında sunum konusuna göre kategori üret.
- Teknik belgelerde teknik konuya göre alt kategori üret.
- Çok genel klasör isimleri kullanma.
- "Belgeler", "Dosyalar", "Genel", "Karışık", "PDF" gibi tek başına anlamsız isimler önerme.
- Klasör yolu okunabilir, düzenli ve profesyonel olsun.
""".trimIndent()

        return sendTextPrompt(prompt, 50, 0.2)
    }

    // Görseli mevcut klasörlerden en uygun olana eşleştirir.
    suspend fun classifyImage(
        file: File,
        folders: List<UserFolder>
    ): String? {
        if (!file.exists()) return null
        if (folders.isEmpty()) return null

        val imageDataUrl = getImageDataUrl(file) ?: return null

        val foldersText = folders.joinToString("\n") { folder ->

            val parentInfo =
                folders.find { parent -> parent.id == folder.parentId }
                    ?.let { parent ->
                        "Üst klasör: ${parent.name}"
                    } ?: "Ana klasör"

            """
    Klasör adı: ${folder.name}
    $parentInfo
    Açıklama: ${folder.description}
    """.trimIndent()
        }

        val prompt = """
Sen gelişmiş bir AI görsel dosya organizasyon sistemisin.

Görevin:
Verilen görseli analiz ederek,
kullanıcının mevcut klasörleri arasından
EN UYGUN klasörü seçmek.

Analiz ederken şunlara dikkat et:
- Görseldeki nesneler
- Yazılar
- Ekran görüntüsü olup olmadığı
- Belge/fatura olup olmadığı
- Ders notu olup olmadığı
- Yazılım kodu içerip içermediği
- Sunum/slayt görüntüsü olup olmadığı
- Grafik, tablo veya teknik içerik
- Kamera fotoğrafı mı ekran görüntüsü mü olduğu
- Yapay zeka, yazılım, finans, eğitim gibi konular

Kullanıcının mevcut klasörleri:
$foldersText

Kurallar:
- Alt klasörler varsa ana klasör yerine en spesifik uygun alt klasörü seç.
- Sadece mevcut klasörlerden birinin adını döndür.
- Açıklama yazma.
- Cümle kurma.
- Markdown kullanma.
- Yeni klasör oluşturma.
- Mevcut klasör gerçekten görsel içeriğiyle ilişkiliyse seç.
- Zayıf benzerliklerde mevcut klasörü zorlama.
- Eğer görsel mevcut klasörlerle alakasızsa YENI_KLASOR_GEREKLI yaz.
- Türkçe içerikleri doğru yorumla.
- Görselde yazı varsa onu analiz et.
""".trimIndent()

        val aiText = sendImagePrompt(prompt, imageDataUrl, 50, 0.1)

        return folders.find {
            it.name.equals(aiText, ignoreCase = true)
        }?.name
    }

    // Görsel için yeni klasör yolu önerir.
    // Gerekirse AnaKategori/AltKategori üretir.
    suspend fun suggestFolderNameForImage(
        file: File
    ): String? {
        if (!file.exists()) return null

        val imageDataUrl = getImageDataUrl(file) ?: return null

        val prompt = """
Sen görseller için kısa, temiz ve anlamlı Türkçe klasör yolu öneren gelişmiş bir AI sistemisin.

Görevin:
Verilen görsel için en uygun yeni klasör yolunu üretmek.

Kurallar:
- Sadece klasör yolunu yaz.
- Açıklama yazma.
- Cümle kurma.
- Markdown kullanma.
- Türkçe yaz.
- En fazla 2 seviyeli klasör yapısı kullan.
- Format şu şekilde olmalı:
  AnaKategori/AltKategori

Örnek cevaplar:
Dersler/Matematik
Dersler/Makine Öğrenmesi
Yazılım/Kotlin
Yazılım/Android
Belgeler/Faturalar
Belgeler/Kimlik
Görseller/Kamera
Görseller/Ekran Görüntüleri
Yemekler/Sebze Yemekleri
Yemekler/Tatlılar

Kategori seçme kuralları:
- Ders notu, okul, sınav, ödev veya akademik görselse Dersler/... formatını kullan.
- Yazılım kodu, hata ekranı, IDE, terminal veya programlama görseliyse Yazılım/... formatını kullan.
- Fatura, belge, kimlik, sözleşme veya resmi evrak ise Belgeler/... formatını kullan.
- Kamera fotoğrafıysa görselin temasına göre Görseller/... veya daha uygun ana kategori kullan.
- Yemek, tarif veya tabak görseliyse Yemekler/... formatını kullan.
- Ekran görüntüsüyse içeriğine göre kategori belirle.
- Çok genel klasör isimleri kullanma.
- "Resimler", "Görseller", "Genel", "Karışık" gibi tek başına anlamsız isimler önerme.
- Klasör yolu okunabilir, düzenli ve profesyonel olsun.
""".trimIndent()

        return sendImagePrompt(prompt, imageDataUrl, 50, 0.2)
    }

    private suspend fun sendTextPrompt(
        prompt: String,
        maxTokens: Int,
        temperature: Double
    ): String? {
        return try {
            val response = OpenAIService.api.classifyFile(
                OpenAIResponseRequest(
                    model = "gpt-4.1-mini",
                    input = listOf(
                        InputItem(
                            role = "user",
                            content = listOf(
                                ContentItem(
                                    type = "input_text",
                                    text = prompt
                                )
                            )
                        )
                    ),
                    max_output_tokens = maxTokens,
                    temperature = temperature
                )
            )

            response.output
                .flatMap { it.content }
                .firstOrNull { it.type == "output_text" }
                ?.text
                ?.trim()
                ?.replace("\"", "")
                ?.takeIf { it.isNotBlank() }

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private suspend fun sendImagePrompt(
        prompt: String,
        imageDataUrl: String,
        maxTokens: Int,
        temperature: Double
    ): String? {
        return try {
            val response = OpenAIService.api.classifyFile(
                OpenAIResponseRequest(
                    model = "gpt-4.1-mini",
                    input = listOf(
                        InputItem(
                            role = "user",
                            content = listOf(
                                ContentItem(
                                    type = "input_text",
                                    text = prompt
                                ),
                                ContentItem(
                                    type = "input_image",
                                    image_url = imageDataUrl
                                )
                            )
                        )
                    ),
                    max_output_tokens = maxTokens,
                    temperature = temperature
                )
            )

            response.output
                .flatMap { it.content }
                .firstOrNull { it.type == "output_text" }
                ?.text
                ?.trim()
                ?.replace("\"", "")
                ?.takeIf { it.isNotBlank() }

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getImageDataUrl(file: File): String? {
        val mimeType = when (file.extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> return null
        }

        val imageBase64 = Base64.encodeToString(
            file.readBytes(),
            Base64.NO_WRAP
        )

        return "data:$mimeType;base64,$imageBase64"
    }
}