package com.viralstudio.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.data.export.FfmpegCommandBuilder
import com.viralstudio.app.data.export.SrtSubtitleGenerator
import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsEmerald
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary

@Composable
fun ExportEditorScreen(story: GeneratedStory?) {
    val context = LocalContext.current
    var resolution by remember { mutableStateOf("1080x1920") }
    var fps by remember { mutableIntStateOf(30) }
    var burnSubs by remember { mutableStateOf(true) }
    var bgmVol by remember { mutableFloatStateOf(20f) }

    val srtText = remember(story) {
        if (story != null) SrtSubtitleGenerator.generate(story.scenes)
        else "1\n00:00:00,000 --> 00:00:10,000\nGenerate a story in Story AI to build real subtitles."
    }
    val ffmpegCmd = remember(resolution, fps, burnSubs, bgmVol) {
        FfmpegCommandBuilder.buildExportCommand(
            resolution = resolution,
            fps = fps,
            burnSubtitles = burnSubs,
            bgmVolumePercent = bgmVol.toInt(),
            outputFileName = "viral_studio_${resolution}_${fps}fps.mp4"
        )
    }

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
                    Text("9:16 Vertical • FFmpeg & SRT Export", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "v1.0.0", isWorking = true)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("OUTPUT SETTINGS", color = VsCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("1080x1920", "720x1280").forEach { res ->
                            FilterChip(selected = resolution == res, onClick = { resolution = res }, label = { Text(res, fontSize = 11.sp) })
                        }
                        listOf(30, 24).forEach { f ->
                            FilterChip(selected = fps == f, onClick = { fps = f }, label = { Text("${f} FPS", fontSize = 11.sp) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Burn-in Subtitles (.SRT)", color = VsTextPrimary, fontSize = 13.sp)
                        Switch(checked = burnSubs, onCheckedChange = { burnSubs = it })
                    }
                    Text("Background Music Volume: ${bgmVol.toInt()}%", color = VsTextSecondary, fontSize = 11.sp)
                    Slider(value = bgmVol, onValueChange = { bgmVol = it }, valueRange = 0f..60f)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("FFMPEG RENDER COMMAND", color = VsCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("FFmpeg Command", ffmpegCmd))
                            Toast.makeText(context, "FFmpeg command copied!", Toast.LENGTH_SHORT).show()
                        }) { Text("Copy", fontSize = 10.sp) }
                    }
                    Text(ffmpegCmd, color = VsEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("GENERATED SUBTITLES (.SRT)", color = VsCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Viral Studio Subtitles", srtText))
                            Toast.makeText(context, "SRT subtitles copied!", Toast.LENGTH_SHORT).show()
                        }) { Text("Copy SRT", fontSize = 10.sp) }
                    }
                    Text(srtText, color = VsTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
