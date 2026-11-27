package com.example.aiorganizer.ui.screens

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aiorganizer.data.ai.AIFileClassifier
import com.example.aiorganizer.data.ai.DocxReader
import com.example.aiorganizer.data.ai.ExcelReader
import com.example.aiorganizer.data.ai.PdfReader
import com.example.aiorganizer.data.ai.PptxReader
import com.example.aiorganizer.data.ai.TextFileReader
import com.example.aiorganizer.data.database.AppDatabase
import com.example.aiorganizer.data.database.DatabaseProvider
import com.example.aiorganizer.data.model.ActivityLog
import com.example.aiorganizer.data.model.OrganizedFile
import com.example.aiorganizer.data.model.SourceSetting
import com.example.aiorganizer.data.model.UserFolder
import com.example.aiorganizer.notifications.NotificationHelper
import com.example.aiorganizer.services.FileMatcher
import com.example.aiorganizer.services.FileMover
import com.example.aiorganizer.services.FileScanner
import com.example.aiorganizer.services.ImageTextAnalyzer
import kotlinx.coroutines.launch
import java.io.File

data class SourceItem(
    val title: String,
    val subtitle: String
)

@Composable
fun SourcesScreen(
    padding: PaddingValues,
    selectedMode: AppMode
) {
    val accentColor = getAccentColor(selectedMode)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { DatabaseProvider.getDatabase(context) }

    var scannedFiles by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    val sources = listOf(
        SourceItem("Downloads", "İndirilen dosyaları izle"),
        SourceItem("Documents", "Belge dosyalarını izle"),
        SourceItem("Screenshots", "Ekran görüntülerini izle"),
        SourceItem("Camera", "Kamera fotoğraflarını izle"),
        SourceItem("WhatsApp Images", "WhatsApp medya görsellerini izle"),
        SourceItem("WhatsApp Documents", "WhatsApp belge dosyalarını izle"),
        SourceItem("Recordings", "Telefon ses kayıtlarını izle")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(getBackground(selectedMode))
            .padding(padding)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = 16.dp,
            bottom = 28.dp
        )
    ) {
        item {
            Text(
                text = "Kaynaklar",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "AI’nin izleyeceği dosya kaynakları",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        items(sources) { source ->
            SourceCard(
                source = source,
                accentColor = accentColor,
                db = db
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {

                        val enabledSources = db.sourceSettingDao()
                            .getAllSettings()
                            .filter { it.isEnabled }
                            .map { it.sourceName }

                        val files = FileScanner.scanSources(
                            context = context,
                            sourceNames = enabledSources
                        )

                        db.folderDao().deleteOrphanFolders()

                        var folders = db.folderDao().getAllFolders()

                        var movedCount = 0
                        var aiCreatedFolderCount = 0

                        files.forEach { file ->

                            val extension = file.extension.lowercase()

                            val extraText = if (ImageTextAnalyzer.isImageFile(file)) {
                                ImageTextAnalyzer.extractTextFromImage(
                                    context = context,
                                    file = file
                                )
                            } else {
                                ""
                            }

                            val match = FileMatcher.matchFileToFolder(
                                file = file,
                                folders = folders,
                                extraText = extraText
                            )

                            var targetFolder = match.folder
                            var aiUsed = false

                            val forceSubFolder = shouldForceAiSubFolder(
                                folder = targetFolder,
                                extension = extension
                            )

                            if ((targetFolder == null || forceSubFolder) && extension == "pdf") {
                                val pdfText = PdfReader.extractText(
                                    context = context,
                                    file = file
                                )

                                targetFolder = findOrCreateAiFolderFromText(
                                    db = db,
                                    file = file,
                                    contentText = pdfText,
                                    folders = folders,
                                    forceCreateSubFolder = forceSubFolder,
                                    onFolderCreated = { newFolder ->
                                        folders = db.folderDao().getAllFolders()
                                        aiCreatedFolderCount++
                                    }
                                )

                                if (targetFolder != null) {
                                    aiUsed = true
                                }
                            }

                            if ((targetFolder == null || shouldForceAiSubFolder(targetFolder, extension)) &&
                                ImageTextAnalyzer.isImageFile(file)
                            ) {
                                val forceImageSubFolder = shouldForceAiSubFolder(
                                    folder = targetFolder,
                                    extension = extension
                                )

                                if (!forceImageSubFolder) {
                                    val aiFolderName = AIFileClassifier.classifyImage(
                                        file = file,
                                        folders = folders
                                    )

                                    val existingAiFolder = folders.find {
                                        it.name.equals(aiFolderName, ignoreCase = true)
                                    }

                                    if (existingAiFolder != null && !isBroadParentFolder(existingAiFolder)) {
                                        targetFolder = existingAiFolder
                                        aiUsed = true
                                    }
                                }

                                if (targetFolder == null || shouldForceAiSubFolder(targetFolder, extension)) {
                                    val suggestedFolderName =
                                        AIFileClassifier.suggestFolderNameForImage(file = file)

                                    if (!suggestedFolderName.isNullOrBlank()) {
                                        val cleanFolderName = cleanFolderName(suggestedFolderName)

                                        val existingSuggestedFolder = findExistingFolderByPath(
                                            folders = folders,
                                            folderPath = cleanFolderName
                                        )

                                        if (existingSuggestedFolder != null) {
                                            targetFolder = existingSuggestedFolder
                                        } else {
                                            targetFolder = createAiFolder(
                                                db = db,
                                                folderName = cleanFolderName
                                            )

                                            folders = db.folderDao().getAllFolders()
                                            aiCreatedFolderCount++

                                            logAiFolderCreated(
                                                db = db,
                                                folderName = cleanFolderName
                                            )
                                        }

                                        aiUsed = true
                                    }
                                }
                            }

                            if ((targetFolder == null || shouldForceAiSubFolder(targetFolder, extension)) &&
                                extension == "txt"
                            ) {
                                val textContent = TextFileReader.readTextFile(file)

                                targetFolder = findOrCreateAiFolderFromText(
                                    db = db,
                                    file = file,
                                    contentText = textContent,
                                    folders = folders,
                                    forceCreateSubFolder = shouldForceAiSubFolder(targetFolder, extension),
                                    onFolderCreated = { newFolder ->
                                        folders = db.folderDao().getAllFolders()
                                        aiCreatedFolderCount++
                                    }
                                )

                                if (targetFolder != null) {
                                    aiUsed = true
                                }
                            }

                            if ((targetFolder == null || shouldForceAiSubFolder(targetFolder, extension)) &&
                                extension == "docx"
                            ) {
                                val docxText = DocxReader.extractText(file)

                                targetFolder = findOrCreateAiFolderFromText(
                                    db = db,
                                    file = file,
                                    contentText = docxText,
                                    folders = folders,
                                    forceCreateSubFolder = shouldForceAiSubFolder(targetFolder, extension),
                                    onFolderCreated = { newFolder ->
                                        folders = db.folderDao().getAllFolders()
                                        aiCreatedFolderCount++
                                    }
                                )

                                if (targetFolder != null) {
                                    aiUsed = true
                                }
                            }

                            if ((targetFolder == null || shouldForceAiSubFolder(targetFolder, extension)) &&
                                extension == "xlsx"
                            ) {
                                val excelText = ExcelReader.extractText(file)

                                targetFolder = findOrCreateAiFolderFromText(
                                    db = db,
                                    file = file,
                                    contentText = excelText,
                                    folders = folders,
                                    forceCreateSubFolder = shouldForceAiSubFolder(targetFolder, extension),
                                    onFolderCreated = { newFolder ->
                                        folders = db.folderDao().getAllFolders()
                                        aiCreatedFolderCount++
                                    }
                                )

                                if (targetFolder != null) {
                                    aiUsed = true
                                }
                            }

                            if ((targetFolder == null || shouldForceAiSubFolder(targetFolder, extension)) &&
                                extension == "pptx"
                            ) {
                                val pptText = PptxReader.extractText(file)

                                targetFolder = findOrCreateAiFolderFromText(
                                    db = db,
                                    file = file,
                                    contentText = pptText,
                                    folders = folders,
                                    forceCreateSubFolder = shouldForceAiSubFolder(targetFolder, extension),
                                    onFolderCreated = { newFolder ->
                                        folders = db.folderDao().getAllFolders()
                                        aiCreatedFolderCount++
                                    }
                                )

                                if (targetFolder != null) {
                                    aiUsed = true
                                }
                            }

                            if (targetFolder != null && !isBroadParentFolder(targetFolder)) {
                                val moved = FileMover.moveFileToFolder(
                                    file = file,
                                    targetFolderPath = targetFolder.path
                                )

                                if (moved) {
                                    movedCount++

                                    db.organizedFileDao().insertFile(
                                        OrganizedFile(
                                            fileName = file.name,
                                            filePath = "${targetFolder.path}/${file.name}",
                                            folderId = targetFolder.id,
                                            folderName = targetFolder.name
                                        )
                                    )

                                    val displayFolderPath = getDisplayFolderPath(
                                        folder = targetFolder,
                                        folders = folders
                                    )

                                    db.activityDao().insertActivity(
                                        ActivityLog(
                                            title = "Dosya taşındı",
                                            message = if (aiUsed) {
                                                "🤖 ${file.name} → $displayFolderPath"
                                            } else {
                                                "${file.name} → $displayFolderPath"
                                            },
                                            type = "MOVE_FILE"
                                        )
                                    )

                                }
                            }
                        }

                        scannedFiles = files.map { it.name }

                        val notificationMessage = if (aiCreatedFolderCount > 0) {
                            "$movedCount dosya taşındı, $aiCreatedFolderCount AI klasörü oluşturuldu"
                        } else {
                            "$movedCount dosya uygun klasöre taşındı"
                        }

                        NotificationHelper.showNotification(
                            context = context,
                            title = "AI Organizer",
                            message = notificationMessage
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Aktif Kaynakları Tara ve Düzenle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        if (scannedFiles.isNotEmpty()) {
            item {
                Text(
                    text = "Bulunan Dosyalar",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            items(scannedFiles) { fileName ->
                FileCard(fileName = fileName)
            }
        }
    }
}

@Composable
private fun SourceCard(
    source: SourceItem,
    accentColor: Color,
    db: AppDatabase
) {
    val scope = rememberCoroutineScope()

    var enabled by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {
        val savedSetting = db.sourceSettingDao().getSetting(source.title)

        enabled = savedSetting?.isEnabled ?: true

        if (savedSetting == null) {
            db.sourceSettingDao().saveSetting(
                SourceSetting(
                    sourceName = source.title,
                    isEnabled = true
                )
            )
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1F2937).copy(alpha = 0.85f)
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = accentColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (source.title) {
                        "Downloads" -> Icons.Default.Download
                        "Screenshots" -> Icons.Default.Image
                        "Camera" -> Icons.Default.Image
                        "WhatsApp Images" -> Icons.Default.Image
                        "WhatsApp Documents" -> Icons.Default.Description
                        else -> Icons.Default.Description
                    },
                    contentDescription = null,
                    tint = accentColor
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = source.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = source.subtitle,
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it

                    scope.launch {
                        db.sourceSettingDao().saveSetting(
                            SourceSetting(
                                sourceName = source.title,
                                isEnabled = it
                            )
                        )
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = accentColor
                )
            )
        }
    }
}

@Composable
private fun FileCard(
    fileName: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1F2937).copy(alpha = 0.85f)
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "📄",
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = fileName,
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}

private suspend fun findOrCreateAiFolderFromText(
    db: AppDatabase,
    file: File,
    contentText: String,
    folders: List<UserFolder>,
    forceCreateSubFolder: Boolean,
    onFolderCreated: suspend (UserFolder) -> Unit
): UserFolder? {
    if (contentText.isBlank()) return null

    if (!forceCreateSubFolder) {
        val aiFolderName = AIFileClassifier.classifyPdfText(
            fileName = file.name,
            pdfText = contentText,
            folders = folders
        )

        val existingFolder = folders.find {
            it.name.equals(aiFolderName, ignoreCase = true)
        }

        if (existingFolder != null && !isBroadParentFolder(existingFolder)) {
            return existingFolder
        }
    }

    val suggestedFolderName = AIFileClassifier.suggestFolderNameForPdf(
        fileName = file.name,
        pdfText = contentText
    )

    if (suggestedFolderName.isNullOrBlank()) {
        return null
    }

    val cleanFolderName = cleanFolderName(suggestedFolderName)

    val updatedFolders = db.folderDao().getAllFolders()

    val existingSuggestedFolder = findExistingFolderByPath(
        folders = updatedFolders,
        folderPath = cleanFolderName
    )

    if (existingSuggestedFolder != null) {
        return existingSuggestedFolder
    }

    val newFolder = createAiFolder(
        db = db,
        folderName = cleanFolderName
    )

    onFolderCreated(newFolder)

    logAiFolderCreated(
        db = db,
        folderName = cleanFolderName
    )

    return newFolder
}

private suspend fun createAiFolder(
    db: AppDatabase,
    folderName: String
): UserFolder {
    val parts = folderName
        .split("/")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val basePath = File(
        Environment.getExternalStorageDirectory(),
        "AI Organizer"
    ).absolutePath

    if (parts.isEmpty()) {
        return createSingleAiFolder(
            db = db,
            folderName = "AI Dosyaları",
            parentId = null,
            folderPath = "$basePath/AI Dosyaları"
        )
    }

    var parentFolder: UserFolder? = null
    var currentPath = basePath

    parts.forEach { part ->

        currentPath = "$currentPath/$part"

        val existingFolder = if (parentFolder == null) {
            db.folderDao().getRootFolderByName(part)
        } else {
            db.folderDao().getSubFolderByName(part, parentFolder!!.id)
        }

        parentFolder = existingFolder ?: createSingleAiFolder(
            db = db,
            folderName = part,
            parentId = parentFolder?.id,
            folderPath = currentPath
        )
    }

    return parentFolder!!
}

private suspend fun createSingleAiFolder(
    db: AppDatabase,
    folderName: String,
    parentId: Int?,
    folderPath: String
): UserFolder {
    File(folderPath).mkdirs()

    val newFolderId = db.folderDao().insertFolder(
        UserFolder(
            name = folderName,
            description = "AI tarafından önerildi",
            path = folderPath,
            parentId = parentId,
            isActive = true
        )
    ).toInt()

    return UserFolder(
        id = newFolderId,
        name = folderName,
        description = "AI tarafından önerildi",
        path = folderPath,
        parentId = parentId,
        isActive = true
    )
}

private suspend fun logAiFolderCreated(
    db: AppDatabase,
    folderName: String
) {
    db.activityDao().insertActivity(
        ActivityLog(
            title = "AI klasör oluşturdu",
            message = "$folderName klasörü oluşturuldu",
            type = "CREATE_FOLDER"
        )
    )
}

private fun cleanFolderName(name: String): String {
    return name
        .split("/")
        .map { part ->
            part
                .replace("\\", "-")
                .replace(":", "")
                .replace("*", "")
                .replace("?", "")
                .replace("\"", "")
                .replace("<", "")
                .replace(">", "")
                .replace("|", "")
                .trim()
        }
        .filter { it.isNotBlank() }
        .joinToString("/")
        .ifBlank { "AI Dosyaları" }
}

private fun isBroadParentFolder(folder: UserFolder?): Boolean {
    if (folder == null) return false

    val broadFolders = listOf(
        "dersler",
        "yazılım",
        "yazilim",
        "belgeler",
        "yemekler",
        "finans",
        "görseller",
        "gorseller"
    )

    return folder.parentId == null &&
            folder.name.trim().lowercase() in broadFolders
}

private fun shouldForceAiSubFolder(
    folder: UserFolder?,
    extension: String
): Boolean {
    if (!isBroadParentFolder(folder)) return false

    val aiReadableExtensions = listOf(
        "pdf",
        "txt",
        "docx",
        "xlsx",
        "pptx",
        "jpg",
        "jpeg",
        "png",
        "webp"
    )

    return extension.lowercase() in aiReadableExtensions
}

private fun findExistingFolderByPath(
    folders: List<UserFolder>,
    folderPath: String
): UserFolder? {
    val parts = folderPath
        .split("/")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (parts.isEmpty()) return null

    var currentParentId: Int? = null
    var currentFolder: UserFolder? = null

    parts.forEach { part ->
        currentFolder = folders.find {
            it.name.equals(part, ignoreCase = true) &&
                    it.parentId == currentParentId
        }

        if (currentFolder == null) {
            return null
        }

        currentParentId = currentFolder!!.id
    }

    return currentFolder
}
private fun getDisplayFolderPath(
    folder: UserFolder,
    folders: List<UserFolder>
): String {
    val parentFolder = folders.find {
        it.id == folder.parentId
    }

    return if (parentFolder != null) {
        "${parentFolder.name}/${folder.name}"
    } else {
        folder.name
    }
}