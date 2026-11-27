package com.example.aiorganizer.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.aiorganizer.data.database.DatabaseProvider
import com.example.aiorganizer.data.model.ActivityLog
import com.example.aiorganizer.data.model.OrganizedFile
import com.example.aiorganizer.data.model.UserFolder
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailScreen(
    padding: PaddingValues,
    folderId: Int,
    folderName: String,
    selectedMode: AppMode,
    onSubFolderClick: (UserFolder) -> Unit
) {
    val context = LocalContext.current
    val db = remember { DatabaseProvider.getDatabase(context) }
    val scope = rememberCoroutineScope()
    val accentColor = getAccentColor(selectedMode)

    var files by remember { mutableStateOf<List<OrganizedFile>>(emptyList()) }
    var subFolders by remember { mutableStateOf<List<UserFolder>>(emptyList()) }
    var fileToDelete by remember { mutableStateOf<OrganizedFile?>(null) }
    var subFolderToDelete by remember {
        mutableStateOf<UserFolder?>(null)
    }

    var selectedCategory by remember { mutableStateOf(FileCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSort by remember { mutableStateOf(SortType.NEWEST) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val visibleFiles = remember(files, selectedCategory, searchQuery, selectedSort) {
        val categoryFiltered =
            if (selectedCategory == FileCategory.ALL) files
            else files.filter { getFileCategory(it.fileName) == selectedCategory }

        val searchFiltered = categoryFiltered.filter {
            it.fileName.contains(searchQuery, ignoreCase = true)
        }

        sortFiles(searchFiltered, selectedSort)
    }

    suspend fun refreshFiles() {
        val dbFiles = db.organizedFileDao().getFilesByFolder(folderId)

        dbFiles.forEach { organizedFile ->
            if (!File(organizedFile.filePath).exists()) {
                db.organizedFileDao().deleteFileById(organizedFile.id)
            }
        }

        files = db.organizedFileDao().getFilesByFolder(folderId)
        subFolders = db.folderDao().getSubFolders(folderId)
    }

    LaunchedEffect(folderId) {
        refreshFiles()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(getBackground(selectedMode))
            .padding(padding)
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Text(
                text = folderName,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        if (subFolders.isNotEmpty()) {
            item {
                Text(
                    text = "Alt Klasörler",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            items(
                items = subFolders,
                key = { it.id }
            ) { folder ->

                val dismissState = rememberDismissState(
                    confirmStateChange = { value ->

                        if (value == DismissValue.DismissedToStart) {
                            subFolderToDelete = folder
                        }

                        false
                    }
                )
                //swipe silme
                SwipeToDismiss(
                    state = dismissState,
                    directions = setOf(DismissDirection.EndToStart),

                    background = {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 6.dp)
                                .background(
                                    Color(0xFF7F1D1D),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(end = 24.dp),

                            contentAlignment = Alignment.CenterEnd
                        ) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Sil",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                    },

                    dismissContent = {

                        SubFolderCard(
                            folder = folder,
                            accentColor = accentColor,
                            onClick = {
                                onSubFolderClick(folder)
                            }
                        )
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (files.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Dosya ara...",
                                color = Color.Gray
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = accentColor
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF1B2430),
                            unfocusedContainerColor = Color(0xFF1B2430),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = accentColor,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Box {
                        FilledIconButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier.size(58.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color(0xFF1B2430)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sort,
                                contentDescription = null,
                                tint = accentColor
                            )
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                            modifier = Modifier.background(Color(0xFF111827))
                        ) {
                            SortType.entries.forEach { sortType ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = sortType.title,
                                            color = Color.White
                                        )
                                    },
                                    onClick = {
                                        selectedSort = sortType
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FileCategory.entries.forEach { category ->
                        val count =
                            if (category == FileCategory.ALL) files.size
                            else files.count { getFileCategory(it.fileName) == category }

                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text("${category.title} $count") },
                            leadingIcon = {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                                containerColor = Color(0xFF1F2937),
                                labelColor = Color.LightGray,
                                iconColor = Color.LightGray
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == category,
                                borderColor = Color.Transparent,
                                selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        if (files.isEmpty() && subFolders.isEmpty()) {
            item {
                EmptyCategoryBox(
                    selectedCategory = selectedCategory,
                    accentColor = accentColor,
                    searchQuery = searchQuery,
                    hasSubFolders = false
                )
            }
        } else if (files.isNotEmpty() && visibleFiles.isEmpty()) {
            item {
                EmptyCategoryBox(
                    selectedCategory = selectedCategory,
                    accentColor = accentColor,
                    searchQuery = searchQuery,
                    hasSubFolders = subFolders.isNotEmpty()
                )
            }
        } else {
            items(
                items = visibleFiles,
                key = { it.id }
            ) { file ->
                val dismissState = rememberDismissState(
                    confirmStateChange = { value ->
                        if (value == DismissValue.DismissedToStart) {
                            fileToDelete = file
                        }
                        false
                    }
                )

                SwipeToDismiss(
                    state = dismissState,
                    directions = setOf(DismissDirection.EndToStart),
                    background = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp)
                                .background(
                                    color = Color(0xFF7F1D1D),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(end = 24.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Sil",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    dismissContent = {
                        FileCard(
                            file = file,
                            accentColor = accentColor,
                            onClick = {
                                val realFile = File(file.filePath)

                                if (!realFile.exists()) {
                                    scope.launch {
                                        db.organizedFileDao().deleteFileById(file.id)
                                        refreshFiles()
                                    }
                                    return@FileCard
                                }

                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.provider",
                                    realFile
                                )

                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, getMimeType(file.fileName))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }

                                context.startActivity(intent)
                            }
                        )
                    }
                )
            }
        }
    }

    if (fileToDelete != null) {
        DeleteFileDialog(
            fileName = fileToDelete!!.fileName,
            accentColor = accentColor,
            onDismiss = { fileToDelete = null },
            onConfirm = {
                scope.launch {
                    val selectedFile = fileToDelete!!
                    val realFile = File(selectedFile.filePath)

                    if (realFile.exists()) {
                        realFile.delete()
                    }

                    db.organizedFileDao().deleteFileById(selectedFile.id)

                    db.activityDao().insertActivity(
                        ActivityLog(
                            title = "Dosya silindi",
                            message = "${selectedFile.fileName} kaldırıldı",
                            type = "DELETE_FILE"
                        )
                    )

                    fileToDelete = null
                    refreshFiles()
                }
            }
        )
    }
    if (subFolderToDelete != null) {

        DeleteFolderDialog(
            folderName = subFolderToDelete!!.name,
            accentColor = accentColor,

            onDismiss = {
                subFolderToDelete = null
            },

            onConfirm = {

                scope.launch {

                    val selectedFolder = subFolderToDelete!!

                    db.folderDao().deleteFolder(selectedFolder)

                    val realFolder = File(selectedFolder.path)

                    if (realFolder.exists()) {
                        realFolder.deleteRecursively()
                    }

                    db.activityDao().insertActivity(
                        ActivityLog(
                            title = "Alt klasör silindi",
                            message = "${selectedFolder.name} kaldırıldı",
                            type = "DELETE_FOLDER"
                        )
                    )

                    subFolderToDelete = null

                    refreshFiles()
                }
            }
        )
    }
}

@Composable
private fun SubFolderCard(
    folder: UserFolder,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1F2937)
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = folder.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Alt klasör",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private enum class FileCategory(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    ALL("Tümü", Icons.Default.InsertDriveFile),
    PDF("PDF", Icons.Default.Description),
    IMAGE("Resim", Icons.Default.Image),
    VIDEO("Video", Icons.Default.PlayArrow),
    ARCHIVE("Arşiv", Icons.Default.FolderZip),
    DOCUMENT("Belge", Icons.Default.Description),
    OTHER("Diğer", Icons.Default.InsertDriveFile)
}

private enum class SortType(
    val title: String
) {
    NEWEST("En yeni"),
    OLDEST("En eski"),
    AZ("A-Z"),
    ZA("Z-A")
}

@Composable
private fun EmptyCategoryBox(
    selectedCategory: FileCategory,
    accentColor: Color,
    searchQuery: String,
    hasSubFolders: Boolean
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1F2937)
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = selectedCategory.icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(46.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (searchQuery.isBlank()) {
                        if (hasSubFolders) {
                            "Bu klasörde alt klasörler var"
                        } else {
                            "Bu klasörde dosya yok"
                        }
                    } else {
                        "Arama sonucu bulunamadı"
                    },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (searchQuery.isBlank()) {
                        if (hasSubFolders) {
                            "Dosyalar alt klasörlerin içinde olabilir."
                        } else {
                            "${selectedCategory.title} kategorisine ait dosya bulunamadı."
                        }
                    } else {
                        "\"$searchQuery\" ile eşleşen dosya yok."
                    },
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun FileCard(
    file: OrganizedFile,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1F2937)
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Icon(
                imageVector = getFileIcon(file.fileName),
                contentDescription = null,
                tint = getFileIconColor(file.fileName, accentColor),
                modifier = Modifier.size(36.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = file.fileName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = Color.Gray.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DeleteFileDialog(
    fileName: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        containerColor = Color(0xFF111827),
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = Color(0xFFF87171),
                modifier = Modifier.size(44.dp)
            )
        },
        title = {
            Text(
                text = "Dosya silinsin mi?",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = fileName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bu dosya telefondan silinecek ve uygulama listesinden kaldırılacak. Bu işlem geri alınamaz.",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626)
                ),
                onClick = onConfirm
            ) {
                Text("Evet, sil")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Vazgeç",
                    color = accentColor
                )
            }
        }
    )
}

private fun sortFiles(
    files: List<OrganizedFile>,
    sortType: SortType
): List<OrganizedFile> {
    return when (sortType) {
        SortType.NEWEST ->
            files.sortedByDescending { File(it.filePath).lastModified() }

        SortType.OLDEST ->
            files.sortedBy { File(it.filePath).lastModified() }

        SortType.AZ ->
            files.sortedBy { it.fileName.lowercase() }

        SortType.ZA ->
            files.sortedByDescending { it.fileName.lowercase() }
    }
}

private fun getFileCategory(fileName: String): FileCategory {
    val lower = fileName.lowercase()

    return when {
        lower.endsWith(".pdf") ->
            FileCategory.PDF

        lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".png") ||
                lower.endsWith(".webp") ->
            FileCategory.IMAGE

        lower.endsWith(".mp4") ||
                lower.endsWith(".mov") ||
                lower.endsWith(".avi") ||
                lower.endsWith(".mkv") ->
            FileCategory.VIDEO

        lower.endsWith(".zip") ||
                lower.endsWith(".rar") ||
                lower.endsWith(".7z") ->
            FileCategory.ARCHIVE

        lower.endsWith(".doc") ||
                lower.endsWith(".docx") ||
                lower.endsWith(".xls") ||
                lower.endsWith(".xlsx") ||
                lower.endsWith(".ppt") ||
                lower.endsWith(".pptx") ||
                lower.endsWith(".txt") ->
            FileCategory.DOCUMENT

        else ->
            FileCategory.OTHER
    }
}

fun getFileIcon(fileName: String): androidx.compose.ui.graphics.vector.ImageVector {
    val lower = fileName.lowercase()

    return when {
        lower.endsWith(".pdf") ->
            Icons.Default.Description

        lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".png") ||
                lower.endsWith(".webp") ->
            Icons.Default.Image

        lower.endsWith(".mp4") ||
                lower.endsWith(".mov") ||
                lower.endsWith(".avi") ||
                lower.endsWith(".mkv") ->
            Icons.Default.PlayArrow

        lower.endsWith(".zip") ||
                lower.endsWith(".rar") ||
                lower.endsWith(".7z") ->
            Icons.Default.FolderZip

        lower.endsWith(".doc") ||
                lower.endsWith(".docx") ||
                lower.endsWith(".xls") ||
                lower.endsWith(".xlsx") ||
                lower.endsWith(".ppt") ||
                lower.endsWith(".pptx") ||
                lower.endsWith(".txt") ->
            Icons.Default.Description

        else ->
            Icons.Default.InsertDriveFile
    }
}

fun getFileIconColor(
    fileName: String,
    accentColor: Color
): Color {
    val lower = fileName.lowercase()

    return when {
        lower.endsWith(".pdf") ->
            Color(0xFFEF4444)

        lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".png") ||
                lower.endsWith(".webp") ->
            Color(0xFF10B981)

        lower.endsWith(".mp4") ||
                lower.endsWith(".mov") ||
                lower.endsWith(".avi") ||
                lower.endsWith(".mkv") ->
            Color(0xFF8B5CF6)

        lower.endsWith(".zip") ||
                lower.endsWith(".rar") ||
                lower.endsWith(".7z") ->
            Color(0xFFF59E0B)

        lower.endsWith(".doc") ||
                lower.endsWith(".docx") ||
                lower.endsWith(".xls") ||
                lower.endsWith(".xlsx") ||
                lower.endsWith(".ppt") ||
                lower.endsWith(".pptx") ||
                lower.endsWith(".txt") ->
            Color(0xFF38BDF8)

        else ->
            accentColor
    }
}

fun getMimeType(fileName: String): String {
    val lower = fileName.lowercase()

    return when {
        lower.endsWith(".pdf") ->
            "application/pdf"

        lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".png") ||
                lower.endsWith(".webp") ->
            "image/*"

        lower.endsWith(".mp4") ||
                lower.endsWith(".mov") ||
                lower.endsWith(".avi") ||
                lower.endsWith(".mkv") ->
            "video/*"

        lower.endsWith(".doc") ->
            "application/msword"

        lower.endsWith(".docx") ->
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

        lower.endsWith(".xls") ->
            "application/vnd.ms-excel"

        lower.endsWith(".xlsx") ->
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

        lower.endsWith(".ppt") ->
            "application/vnd.ms-powerpoint"

        lower.endsWith(".pptx") ->
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"

        lower.endsWith(".txt") ->
            "text/plain"

        lower.endsWith(".zip") ->
            "application/zip"

        lower.endsWith(".rar") ->
            "application/x-rar-compressed"

        lower.endsWith(".7z") ->
            "application/x-7z-compressed"

        else ->
            "*/*"
    }
}