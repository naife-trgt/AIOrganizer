package com.example.aiorganizer.ui.screens

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aiorganizer.data.database.DatabaseProvider
import com.example.aiorganizer.data.model.ActivityLog
import com.example.aiorganizer.data.model.UserFolder
import com.example.aiorganizer.notifications.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.io.File
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FoldersScreen(
    padding: PaddingValues,
    selectedMode: AppMode,
    onFolderClick: (UserFolder) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { DatabaseProvider.getDatabase(context) }
    val accentColor = getAccentColor(selectedMode)

    var folders by remember { mutableStateOf<List<UserFolder>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var folderToDelete by remember { mutableStateOf<UserFolder?>(null) }
    var showDeleteSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        folders = db.folderDao().getRootFolders()
    }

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
                text = "Klasörlerim",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )


            Spacer(modifier = Modifier.height(18.dp))

            AddFolderCard(
                accentColor = accentColor,
                onClick = { showDialog = true }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        items(
            items = folders,
            key = { it.id }
        ) { folder ->

            val dismissState = rememberDismissState(
                confirmStateChange = { value ->
                    if (value == DismissValue.DismissedToStart) {
                        folderToDelete = folder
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
                                Color(0xFF7F1D1D),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(end = 24.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                },
                dismissContent = {
                    FolderCard(
                        folder = folder,
                        accentColor = accentColor,
                        onClick = {
                            onFolderClick(folder)
                        }
                    )
                }
            )
        }
    }

    if (showDialog) {
        AddFolderDialog(
            accentColor = accentColor,
            onDismiss = { showDialog = false },
            onSave = { name, description ->
                scope.launch {
                    val folderPath = createRealFolder(name)

                    db.folderDao().insertFolder(
                        UserFolder(
                            name = name,
                            description = description,
                            path = folderPath,
                            parentId = null,
                            isActive = true
                        )
                    )

                    db.activityDao().insertActivity(
                        ActivityLog(
                            title = "Yeni klasör oluşturuldu",
                            message = "$name klasörü AI Organizer içine eklendi",
                            type = "CREATE_FOLDER"
                        )
                    )

                    folders = db.folderDao().getRootFolders()
                    showDialog = false
                    showSuccessDialog = true

                    NotificationHelper.showNotification(
                        context = context,
                        title = "AI Organizer",
                        message = "$name klasörü oluşturuldu 🎉"
                    )
                }
            }
        )
    }

    if (showSuccessDialog) {
        SuccessDialog(
            accentColor = accentColor,
            onDismiss = { showSuccessDialog = false }
        )
    }

    if (folderToDelete != null) {
        DeleteFolderDialog(
            folderName = folderToDelete!!.name,
            accentColor = accentColor,
            onDismiss = { folderToDelete = null },
            onConfirm = {
                scope.launch {
                    val selectedFolder = folderToDelete!!

                    db.folderDao().deleteSubFoldersByParentId(selectedFolder.id)
                    db.folderDao().deleteFolder(selectedFolder)

                    val realFolder = File(selectedFolder.path)
                    if (realFolder.exists()) {
                        realFolder.deleteRecursively()
                    }

                    db.activityDao().insertActivity(
                        ActivityLog(
                            title = "Klasör silindi",
                            message = "${selectedFolder.name} kaldırıldı",
                            type = "DELETE_FOLDER"
                        )
                    )

                    folders = db.folderDao().getRootFolders()
                    folderToDelete = null
                    showDeleteSuccess = true
                }
            }
        )
    }

    if (showDeleteSuccess) {
        DeleteSuccessDialog(
            accentColor = accentColor,
            onDismiss = { showDeleteSuccess = false }
        )
    }
}

fun createRealFolder(folderName: String): String {
    val mainFolder = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
        "AIOrganizer"
    )

    if (!mainFolder.exists()) {
        mainFolder.mkdirs()
    }

    val safeFolderName = folderName.trim().replace("/", "-")
    val userFolder = File(mainFolder, safeFolderName)

    if (!userFolder.exists()) {
        userFolder.mkdirs()
    }

    return userFolder.absolutePath
}

@Composable
fun AddFolderCard(
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.22f)
        ),
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Yeni Klasör Ekle",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Uygulama telefonda klasörü otomatik oluşturur",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun FolderCard(
    folder: UserFolder,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1F2937).copy(alpha = 0.84f)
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
                    .size(56.dp)
                    .background(
                        accentColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = accentColor
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = folder.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = folder.description,
                    color = Color.LightGray,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = folder.path,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun AddFolderDialog(
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        containerColor = Color(0xFF111827),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(38.dp)
            )
        },
        title = {
            Text(
                text = "Yeni Klasör Oluştur",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Bu klasör telefonunda AIOrganizer içine otomatik oluşturulacak.",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Klasör adı") },
                    placeholder = { Text("Örn: Matematik") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,

                        focusedLabelColor = accentColor,
                        unfocusedLabelColor = Color.LightGray,

                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.Gray,

                        cursorColor = accentColor,

                        focusedPlaceholderColor = Color.Gray,
                        unfocusedPlaceholderColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },

                    label = {
                        Text("Anlam açıklaması")
                    },

                    placeholder = {
                        Text("Örn: türev, integral, matematik notları")
                    },

                    minLines = 3,

                    modifier = Modifier.fillMaxWidth(),

                    colors = OutlinedTextFieldDefaults.colors(

                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,

                        focusedLabelColor = accentColor,
                        unfocusedLabelColor = Color.LightGray,

                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.Gray,

                        cursorColor = accentColor,

                        focusedPlaceholderColor = Color.Gray,
                        unfocusedPlaceholderColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "AI bu açıklamayı dosyaları eşleştirmek için kullanacak.",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                ),
                onClick = {
                    if (name.isNotBlank() && description.isNotBlank()) {
                        onSave(name.trim(), description.trim())
                    }
                }
            ) {
                Text("Oluştur")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun SuccessDialog(
    accentColor: Color,
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2300)
        onDismiss()
    }

    AlertDialog(
        containerColor = Color(0xFF111827),
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(46.dp)
            )
        },
        title = {
            Text(
                text = "Klasör oluşturuldu 🎉",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                KonfettiView(
                    parties = listOf(
                        Party(
                            speed = 0f,
                            maxSpeed = 32f,
                            damping = 0.88f,
                            spread = 360,
                            emitter = Emitter(
                                duration = 1000,
                                TimeUnit.MILLISECONDS
                            ).max(140),
                            position = Position.Relative(0.5, 0.15)
                        )
                    ),
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Yeni klasör hazır!",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Telefonunda AIOrganizer içine eklendi.",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                ),
                onClick = onDismiss
            ) {
                Text("Harika")
            }
        }
    )
}

@Composable
fun DeleteFolderDialog(
    folderName: String,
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
                modifier = Modifier.size(42.dp)
            )
        },
        title = {
            Text(
                text = "Klasör silinsin mi?",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "$folderName klasörü ve içindeki dosyalar silinecek. Bu işlem geri alınamaz.",
                color = Color.LightGray
            )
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
                Text("Vazgeç", color = accentColor)
            }
        }
    )
}

@Composable
fun DeleteSuccessDialog(
    accentColor: Color,
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1700)
        onDismiss()
    }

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
                text = "Klasör silindi 🗑️",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Liste temizlendi. AI artık bu klasörü hedef olarak kullanmayacak.",
                color = Color.LightGray
            )
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                ),
                onClick = onDismiss
            ) {
                Text("Tamam")
            }
        }
    )
}