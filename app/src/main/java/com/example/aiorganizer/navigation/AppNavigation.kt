package com.example.aiorganizer.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.*
import com.example.aiorganizer.ui.screens.FoldersScreen
import com.example.aiorganizer.ui.screens.HomeScreen
import com.example.aiorganizer.ui.screens.SourcesScreen
import androidx.compose.runtime.*
import com.example.aiorganizer.ui.screens.AppMode
import com.example.aiorganizer.ui.screens.FolderDetailScreen
import com.example.aiorganizer.ui.screens.getAccentColor

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val currentRoute =
        navController.currentBackStackEntryAsState().value?.destination?.route

    var selectedMode by remember {
        mutableStateOf(AppMode.AURORA)
    }

    val selectedColor = getAccentColor(selectedMode)

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF111827)
            ) {

                NavigationBarItem(
                    selected = currentRoute == "home",
                    onClick = {
                        navController.navigate("home") {
                            launchSingleTop = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = selectedColor,
                        selectedTextColor = selectedColor,
                        indicatorColor = selectedColor.copy(alpha = 0.15f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    icon = {
                        Icon(Icons.Default.Home, null)
                    },
                    label = {
                        Text("Ana Sayfa")
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == "folders",
                    onClick = {
                        navController.navigate("folders") {
                            launchSingleTop = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = selectedColor,
                        selectedTextColor = selectedColor,
                        indicatorColor = selectedColor.copy(alpha = 0.15f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    icon = {
                        Icon(Icons.Default.Folder, null)
                    },
                    label = {
                        Text("Klasörler")
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == "sources",
                    onClick = {
                        navController.navigate("sources") {
                            launchSingleTop = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = selectedColor,
                        selectedTextColor = selectedColor,
                        indicatorColor = selectedColor.copy(alpha = 0.15f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    icon = {
                        Icon(Icons.Default.Warning, null)
                    },
                    label = {
                        Text("Kaynaklar")
                    }
                )


            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "home"
        ) {
            composable("home") {
                HomeScreen(
                    padding = padding,
                    selectedMode = selectedMode,
                    onModeChange = {
                        selectedMode = it
                    }
                )
            }

            composable("folders") {
                FoldersScreen(
                    padding = padding,
                    selectedMode = selectedMode,
                    onFolderClick = { folder ->
                        navController.navigate(
                            "folderDetail/${folder.id}/${folder.name}"
                        )
                    }
                )
            }

            composable(
                "folderDetail/{folderId}/{folderName}"
            ) { backStackEntry ->

                val folderId =
                    backStackEntry.arguments
                        ?.getString("folderId")
                        ?.toIntOrNull() ?: 0

                val folderName =
                    backStackEntry.arguments
                        ?.getString("folderName") ?: ""
                FolderDetailScreen(
                    padding = padding,
                    folderId = folderId,
                    folderName = folderName,
                    selectedMode = selectedMode,
                    onSubFolderClick = { subFolder ->
                        navController.navigate(
                            "folderDetail/${subFolder.id}/${subFolder.name}"
                        )
                    }
                )
            }

            composable("sources") {
                SourcesScreen(
                    padding = padding,
                    selectedMode = selectedMode
                )
            }


        }
    }
}