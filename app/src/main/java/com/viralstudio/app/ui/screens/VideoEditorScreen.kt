package com.viralstudio.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.data.media.LocalVideoExporter
import com.viralstudio.app.data.media.VideoSceneClip
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsAmber
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import kotlinx.coroutines.launch

@Composable
fun VideoEditorScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("Little Sister's Secret Gift") }
    var use1080p by remember { mutableStateOf(false) }
    var burnSubs by remember { mutableStateOf(true) }
    var isRendering by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var exportedUri by remember { mutableStateOf<Uri?>(null) }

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
                    Text("Auto Video Editor", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Exports real 9:16 H.264 MP4 to Gallery", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "MP4 EXPORT", isWorking = true)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Video Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !use1080p, onClick = { use1080p = false }, label = { Text("720×1280 (Fast)", fontSize = 11.sp) })
                        FilterChip(selected = use1080p, onClick = { use1080p = true }, label = { Text("1080×1920 (HD)", fontSize = 11.sp) })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Burn-in Subtitles", color = VsTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = burnSubs, onCheckedChange = { burnSubs = it })
                    }

                    if (isRendering) {
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = VsCyan)
                        Text("Rendering MP4... ${(progress * 100).toInt()}%", color = VsCyan, fontSize = 11.sp)
                    }

                    GradientPrimaryButton(
                        text = if (isRendering) "Exporting..." else "Export 9:16 MP4 Now (Offline ₹0)",
                        icon = Icons.Default.Movie,
                        onClick = {
                            if (isRendering) return@GradientPrimaryButton
                            isRendering = true
                            progress = 0f
                            val w = if (use1080p) 1080 else 720
                            val h = if (use1080p) 1920 else 1280
                            scope.launch {
                                val clips = listOf(
                                    VideoSceneClip(1, title, "Opening hook — watch till the end!", 3),
                                    VideoSceneClip(2, title, "Consistent locked characters in scene 2", 3),
                                    VideoSceneClip(3, title, "Like, share & follow Viral Studio!", 3)
                                )
                                val result = LocalVideoExporter.exportStoryboardMp4(
                                    context = context,
                                    projectTitle = title,
                                    scenes = clips,
                                    width = w,
                                    height = h,
                                    fps = 30,
                                    burnSubtitles = burnSubs,
                                    onProgress = { progress = it }
                                )
                                isRendering = false
                                result.onSuccess { uri ->
                                    exportedUri = uri
                                    Toast.makeText(context, "Saved MP4 to Movies/ViralStudio!", Toast.LENGTH_LONG).show()
                                }.onFailure { err ->
                                    Toast.makeText(context, "Export failed: ${err.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    )

                    if (exportedUri != null) {
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(exportedUri, "video/mp4")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Play Exported MP4 Video")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsAmber.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, VsAmber.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Honest label: On-device MediaCodec exports a real animated storyboard MP4 (zoom motion + captions). For full AI-generated video clips mixed with voiceover + BGM, use the included backend/video_engine.py FFmpeg pipeline.",
                    color = VsAmber,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
