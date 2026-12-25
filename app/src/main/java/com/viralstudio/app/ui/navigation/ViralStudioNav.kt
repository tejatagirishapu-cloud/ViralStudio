package com.viralstudio.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Default.Home),
    Characters("characters", "Characters", Icons.Default.Person),
    Story("story", "Story AI", Icons.Default.AutoAwesome),
    MediaAudio("media_audio", "Audio", Icons.Default.Mic),
    VideoEditor("video_editor", "Export", Icons.Default.Movie)
}
