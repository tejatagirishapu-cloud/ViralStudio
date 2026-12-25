package com.viralstudio.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.domain.model.VideoProject
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCardElevated
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary

@Composable
fun ProjectsScreen(
    projects: List<VideoProject>,
    onOpenScript: (VideoProject) -> Unit,
    onDeleteProject: (Long) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("My Projects", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("${projects.size} saved locally via Room DB v2", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "WORKING", isWorking = true)
            }
        }

        items(projects, key = { it.id }) { project ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge(text = project.status.uppercase(), isWorking = true)
                            Spacer(Modifier.height(6.dp))
                            Text(project.title, color = VsTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${project.category.shortName} • ${project.language.displayName} • ${project.durationSec}s • ${project.sceneCount} scenes",
                                color = VsTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = { onDeleteProject(project.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = VsTextSecondary)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onOpenScript(project) },
                        colors = ButtonDefaults.buttonColors(containerColor = VsCardElevated),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Full Script", color = VsCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
