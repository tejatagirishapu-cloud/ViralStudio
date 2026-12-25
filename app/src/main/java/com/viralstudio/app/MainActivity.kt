package com.viralstudio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.viralstudio.app.ui.navigation.Screen
import com.viralstudio.app.ui.screens.CharacterStudioScreen
import com.viralstudio.app.ui.screens.HomeScreen
import com.viralstudio.app.ui.screens.OneClickPipelineScreen
import com.viralstudio.app.ui.screens.StoryGeneratorScreen
import com.viralstudio.app.ui.screens.VideoEditorScreen
import com.viralstudio.app.ui.theme.ViralStudioTheme
import com.viralstudio.app.ui.theme.VsBackground
import com.viralstudio.app.ui.viewmodel.MainViewModel
import com.viralstudio.app.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as ViralStudioApp
        setContent {
            ViralStudioTheme {
                val vm: MainViewModel = viewModel(
                    factory = MainViewModelFactory(
                        app.projectRepository,
                        app.trendRepository,
                        app.storyRepository,
                        app.characterRepository,
                        app.settingsRepository
                    )
                )
                ViralStudioRoot(vm)
            }
        }
    }
}

@Composable
private fun ViralStudioRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Screen.Home.route

    val characters by viewModel.characters.collectAsState()
    val storyForm by viewModel.storyForm.collectAsState()
    val generatedStory by viewModel.generatedStory.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        containerColor = VsBackground,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0D101E)) {
                Screen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onStartCreate = { navController.navigate(Screen.VideoEditor.route) },
                    onCategoryClick = { cat ->
                        viewModel.selectCategory(cat)
                        navController.navigate(Screen.Story.route)
                    }
                )
            }
            composable(Screen.Characters.route) {
                CharacterStudioScreen(
                    characters = characters,
                    onSaveCharacter = viewModel::saveCharacter,
                    onToggleLock = viewModel::toggleCharacterLock,
                    onDeleteCharacter = viewModel::deleteCharacter
                )
            }
            composable(Screen.Story.route) {
                StoryGeneratorScreen(
                    form = storyForm,
                    story = generatedStory,
                    isBusy = isBusy,
                    onTopicChange = viewModel::updateTopic,
                    onCategoryChange = viewModel::selectCategory,
                    onLanguageChange = viewModel::selectLanguage,
                    onDurationChange = viewModel::selectDuration,
                    onGenerate = viewModel::generateStory,
                    onSaveStory = {
                        viewModel.saveCurrentStory {
                            navController.navigate(Screen.VideoEditor.route)
                        }
                    }
                )
            }
            composable(Screen.MediaAudio.route) {
                OneClickPipelineScreen(backendBaseUrl = settings.backendBaseUrl)
            }
            composable(Screen.VideoEditor.route) {
                VideoEditorScreen()
            }
        }
    }
}
