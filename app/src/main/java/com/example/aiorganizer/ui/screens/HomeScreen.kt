package com.example.aiorganizer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aiorganizer.data.database.DatabaseProvider
import com.example.aiorganizer.data.model.ActivityLog
import com.example.aiorganizer.data.model.UserFolder

enum class AppMode(
    val title: String,
    val subtitle: String
) {
    AURORA("Aurora", "Mor ve mavi premium görünüm"),
    MIDNIGHT("Midnight", "Derin lacivert tema"),
    CYBER("Cyber", "Neon pembe AI modu"),
    FOREST("Forest", "Koyu yeşil sakin mod"),
    AMOLED("AMOLED", "Tam siyah pil dostu")
}

fun getBackground(mode: AppMode): Brush {
    return when (mode) {
        AppMode.AURORA -> Brush.verticalGradient(
            listOf(
                Color(0xFF0B0620),
                Color(0xFF17113A),
                Color(0xFF241D5A),
                Color(0xFF0F172A)
            )
        )

        AppMode.MIDNIGHT -> Brush.verticalGradient(
            listOf(
                Color(0xFF020617),
                Color(0xFF0F172A),
                Color(0xFF172554),
                Color(0xFF020617)
            )
        )

        AppMode.CYBER -> Brush.verticalGradient(
            listOf(
                Color(0xFF070014),
                Color(0xFF2E1065),
                Color(0xFF701A75),
                Color(0xFF111827)
            )
        )

        AppMode.FOREST -> Brush.verticalGradient(
            listOf(
                Color(0xFF021C12),
                Color(0xFF064E3B),
                Color(0xFF14532D),
                Color(0xFF0F172A)
            )
        )

        AppMode.AMOLED -> Brush.verticalGradient(
            listOf(
                Color.Black,
                Color(0xFF020617),
                Color.Black
            )
        )
    }
}

fun getAccentColor(mode: AppMode): Color {
    return when (mode) {
        AppMode.AURORA -> Color(0xFFA78BFA)
        AppMode.MIDNIGHT -> Color(0xFF38BDF8)
        AppMode.CYBER -> Color(0xFFF472B6)
        AppMode.FOREST -> Color(0xFF34D399)
        AppMode.AMOLED -> Color.White
    }
}

@Composable
fun HomeScreen(
    padding: PaddingValues,
    selectedMode: AppMode,
    onModeChange: (AppMode) -> Unit
) {
    val accentColor = getAccentColor(selectedMode)
    val context = LocalContext.current
    val db = remember { DatabaseProvider.getDatabase(context) }

    var activities by remember {
        mutableStateOf<List<ActivityLog>>(emptyList())
    }

    var folders by remember {
        mutableStateOf<List<UserFolder>>(emptyList())
    }

    LaunchedEffect(Unit) {
        activities = db.activityDao().getAllActivities()
        folders = db.folderDao().getAllFolders()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(getBackground(selectedMode))
            .padding(padding)
    ) {
        BackgroundAuroraLines(accentColor)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                TopHeader(
                    selectedMode = selectedMode,
                    accentColor = accentColor,
                    onModeChange = onModeChange
                )

                Spacer(modifier = Modifier.height(18.dp))

                HeroCard(
                    accentColor = accentColor,
                    activities = activities,
                    folders = folders
                )

                Spacer(modifier = Modifier.height(18.dp))

                MiniInfoRow(accentColor = accentColor)

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Son İşlemler",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            if (activities.isEmpty()) {
                item {
                    EmptyActivityCard(accentColor = accentColor)
                }
            } else {
                items(activities) { activity ->
                    ActivityCard(activity = activity)
                }
            }
        }
    }
}

@Composable
fun BackgroundAuroraLines(
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .alpha(0.55f)
            .background(
                Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.24f),
                        Color.Transparent
                    )
                )
            )
    ) {}

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .offset(y = 120.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.35f),
                        accentColor.copy(alpha = 0.75f),
                        Color.Transparent
                    )
                )
            )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .offset(y = 190.dp)
            .alpha(0.6f)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun TopHeader(
    selectedMode: AppMode,
    accentColor: Color,
    onModeChange: (AppMode) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "AI Organizer",
                color = Color.White,
                fontSize = 31.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Dosyalarını akıllıca düzenle.",
                color = Color(0xFFD1D5DB),
                fontSize = 14.sp
            )
        }

        TopModeSelector(
            selectedMode = selectedMode,
            accentColor = accentColor,
            onModeSelected = onModeChange
        )
    }
}

@Composable
fun HeroCard(
    accentColor: Color,
    activities: List<ActivityLog>,
    folders: List<UserFolder>
) {
    val totalOperations = activities.size
    val movedFiles = activities.count { it.type == "MOVE_FILE" }
   // val deletedFiles = activities.count { it.type == "DELETE_FILE" }
    val folderCount = folders.size

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.09f)
        ),
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                shadowElevation = 24f
            }
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            accentColor.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accentColor.copy(alpha = 0.95f),
                                        Color.White.copy(alpha = 0.28f)
                                    )
                                ),
                                shape = RoundedCornerShape(22.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Akıllı düzenleme aktif",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = "OCR, kaynak seçimi ve otomatik taşıma hazır.",
                            color = Color(0xFFE5E7EB),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HeroStatItem(
                        title = "İşlem",
                        value = totalOperations.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    HeroStatItem(
                        title = "Taşınan",
                        value = movedFiles.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    HeroStatItem(
                        title = "Klasör",
                        value = folderCount.toString(),
                        modifier = Modifier.weight(1f)
                    )


                }
            }
        }
    }
}

@Composable
fun HeroStatItem(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.18f)
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = title,
                color = Color(0xFFD1D5DB),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun MiniInfoRow(
    accentColor: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        MiniInfoCard(
            title = "OCR",
            subtitle = "Görsel okuma",
            icon = Icons.Default.TrackChanges,
            accentColor = accentColor,
            modifier = Modifier.weight(1f)
        )

        MiniInfoCard(
            title = "Güvenli",
            subtitle = "Yerel analiz",
            icon = Icons.Default.Security,
            accentColor = accentColor,
            modifier = Modifier.weight(1f)
        )

        MiniInfoCard(
            title = "DB",
            subtitle = "Senkron",
            icon = Icons.Default.Storage,
            accentColor = accentColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MiniInfoCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.075f)
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .graphicsLayer {
                shadowElevation = 12f
            }
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun TopModeSelector(
    selectedMode: AppMode,
    accentColor: Color,
    onModeSelected: (AppMode) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box {
        Card(
            onClick = {
                expanded = true
            },
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.10f)
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = accentColor
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = selectedMode.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            AppMode.values().forEach { mode ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = mode.title,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = mode.subtitle,
                                fontSize = 12.sp
                            )
                        }
                    },
                    onClick = {
                        onModeSelected(mode)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ActivityCard(
    activity: ActivityLog
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = when (activity.type) {
                "CREATE_FOLDER" -> Color(0xFF14532D).copy(alpha = 0.82f)
                "DELETE_FOLDER" -> Color(0xFF7F1D1D).copy(alpha = 0.82f)
                "MOVE_FILE" -> Color(0xFF1E3A8A).copy(alpha = 0.82f)
                "DELETE_FILE" -> Color(0xFF7F1D1D).copy(alpha = 0.82f)
                else -> Color(0xFF1F2937).copy(alpha = 0.82f)
            }
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .graphicsLayer {
                shadowElevation = 14f
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        Color.White.copy(alpha = 0.13f),
                        shape = RoundedCornerShape(17.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (activity.type) {
                        "CREATE_FOLDER" -> "📁"
                        "DELETE_FOLDER" -> "🗑️"
                        "MOVE_FILE" -> "📄"
                        "DELETE_FILE" -> "❌"
                        else -> "✨"
                    },
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = activity.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = activity.message,
                    color = Color(0xFFD1D5DB),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Az önce",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun EmptyActivityCard(
    accentColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f)
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(38.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Henüz işlem yok",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Kaynakları tara ve ilk akıllı düzenlemeyi başlat.",
                color = Color.LightGray,
                fontSize = 13.sp
            )
        }
    }
}