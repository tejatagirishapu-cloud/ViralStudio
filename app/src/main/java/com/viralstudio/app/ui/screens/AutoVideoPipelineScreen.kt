package com.viralstudio.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.domain.pipeline.AutoVideoPipeline
import com.viralstudio.app.domain.pipeline.AutoVoiceDetector
import com.viralstudio.app.domain.pipeline.AutoVoiceScenePlan
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsPurple
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import java.util.Locale

@Composable
fun AutoVideoPipelineScreen() {
    val context = LocalContext.current
    var scriptText by remember {
        mutableStateOf(
            "Scene 1 (8s): Ananya (surprised): ఈ రోజు మా అన్నయ్య కోసం పెద్ద సర్‌ప్రైజ్ ఉంది!\n" +
                "Scene 2 (9s): Rohan (happy): ఏమిటి చెల్లెమ్మా? నీ చేతిలో ఏముంది?\n" +
                "Scene 3 (10s): Ananya (emotional): నా పాకెట్ మనీ అంతా దాచి నీకు బర్త్‌డే గిఫ్ట్ తెచ్చాను అన్నయ్యా!"
        )
    }
    var plan by remember { mutableStateOf<List<AutoVoiceScenePlan>>(emptyList()) }
    var srtText by remember { mutableStateOf("") }
    var ffmpegCmd by remember { mutableStateOf("") }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) { TextToSpeech(context) { ttsReady = (it == TextToSpeech.SUCCESS) } }

    DisposableEffect(Unit) {
        onDispose { tts.stop(); tts.shutdown() }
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
                    Text("Auto Voice → Video", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Detect voices • Sync SRT • FFmpeg 1080×1920", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "PHASE 4", isWorking = true)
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
                        value = scriptText,
                        onValueChange = { scriptText = it },
                        label = { Text("Paste Ready Script (TE / HI / EN)") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GradientPrimaryButton(
                        text = "Auto-Detect Voices & Build Video Plan",
                        icon = Icons.Default.AutoAwesome,
                        onClick = {
                            val detected = AutoVoiceDetector.detectPlanFromScript(scriptText)
                            plan = detected
                            srtText = AutoVideoPipeline.buildSrt(detected)
                            ffmpegCmd = AutoVideoPipeline.buildFfmpegCommand(detected)
                            Toast.makeText(context, "Detected ${detected.size} scenes!", Toast.LENGTH_SHORT).show()
                        }
                    )
                    if (plan.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                if (!ttsReady) return@OutlinedButton
                                plan.forEachIndexed { idx, sc ->
                                    tts.language = when (sc.language) {
                                        VideoLanguage.TELUGU -> Locale("te", "IN")
                                        VideoLanguage.HINDI -> Locale("hi", "IN")
                                        VideoLanguage.ENGLISH -> Locale("en", "IN")
                                    }
                                    tts.setSpeechRate(sc.speechRate)
                                    tts.setPitch(sc.speechPitch)
                                    val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                                    tts.speak(sc.dialogue, mode, null, "vs_scene_${sc.sceneNumber}")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            androidx.compose.material3.Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Text("Play Auto-Detected Voices", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        items(plan, key = { it.sceneNumber }) { sc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Scene ${sc.sceneNumber} (${sc.startSec}s–${sc.endSec}s)", color = VsPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${sc.voiceGender} • ${sc.emotionLabel}", color = VsCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(sc.dialogue, color = VsTextPrimary, fontSize = 13.sp)
                    Text("Rate ${"%.2f".format(sc.speechRate)}x • Pitch ${"%.2f".format(sc.speechPitch)}", color = VsTextSecondary, fontSize = 10.sp)
                }
            }
        }

        if (ffmpegCmd.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VsCard),
                    border = BorderStroke(1.dp, VsCyan.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("FFMPEG EXPORT & SRT READY", color = VsCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("FFmpeg Command", "$ffmpegCmd\n\n# captions.srt\n$srtText"))
                                Toast.makeText(context, "FFmpeg & SRT copied!", Toast.LENGTH_SHORT).show()
                            }) { Text("Copy", fontSize = 10.sp) }
                        }
                        Text(ffmpegCmd, color = VsTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Spacer(Modifier.height(4.dp))
                        Text(srtText, color = VsTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
