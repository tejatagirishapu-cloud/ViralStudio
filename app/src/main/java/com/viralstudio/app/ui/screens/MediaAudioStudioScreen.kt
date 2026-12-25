package com.viralstudio.app.ui.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsAmber
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaAudioStudioScreen() {
    val context = LocalContext.current
    var selectedLang by remember { mutableStateOf(VideoLanguage.TELUGU) }
    var voiceGender by remember { mutableStateOf("Female") }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var speechPitch by remember { mutableFloatStateOf(1.05f) }
    var selectedMotion by remember { mutableStateOf("Zoom In") }
    var selectedBgm by remember { mutableStateOf("Emotional Piano") }
    var selectedSfx by remember { mutableStateOf("Sparkle") }
    var scriptText by remember {
        mutableStateOf("ఈ కథలో మొదటి మూడు సెకన్లు మిమ్మల్ని ఆశ్చర్యపరుస్తాయి!")
    }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        TextToSpeech(context) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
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
                    Text("Audio & Motion Studio", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("TE / EN / HI voiceover + 9:16 motion presets", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "TTS WORKING", isWorking = true)
            }
        }

        // Voiceover Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("VOICEOVER LANGUAGE (ON-DEVICE ANDROID TTS)", color = VsCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = selectedLang == lang,
                                onClick = {
                                    selectedLang = lang
                                    scriptText = when (lang) {
                                        VideoLanguage.TELUGU -> "ఈ కథలో మొదటి మూడు సెకన్లు మిమ్మల్ని ఆశ్చర్యపరుస్తాయి!"
                                        VideoLanguage.HINDI -> "इस कहानी के आखिरी पाँच सेकंड आपका दिल जीत लेंगे!"
                                        VideoLanguage.ENGLISH -> "Wait until you see what happens in the last five seconds!"
                                    }
                                },
                                label = { Text(lang.displayName, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Female", "Male").forEach { g ->
                            FilterChip(selected = voiceGender == g, onClick = { voiceGender = g }, label = { Text("$g Voice", fontSize = 11.sp) })
                        }
                    }

                    OutlinedTextField(
                        value = scriptText,
                        onValueChange = { scriptText = it },
                        label = { Text("Narration / Dialogue Line") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Speed: ${"%.1f".format(speechRate)}x", color = VsTextSecondary, fontSize = 11.sp)
                    Slider(value = speechRate, onValueChange = { speechRate = it }, valueRange = 0.7f..1.4f)

                    Text("Pitch: ${"%.2f".format(speechPitch)}", color = VsTextSecondary, fontSize = 11.sp)
                    Slider(value = speechPitch, onValueChange = { speechPitch = it }, valueRange = 0.75f..1.35f)

                    GradientPrimaryButton(
                        text = "Preview Voiceover Now (₹0 Offline)",
                        icon = Icons.Default.PlayArrow,
                        onClick = {
                            if (!ttsReady) {
                                Toast.makeText(context, "TTS initializing...", Toast.LENGTH_SHORT).show()
                                return@GradientPrimaryButton
                            }
                            val locale = when (selectedLang) {
                                VideoLanguage.TELUGU -> Locale("te", "IN")
                                VideoLanguage.HINDI -> Locale("hi", "IN")
                                VideoLanguage.ENGLISH -> Locale("en", "IN")
                            }
                            tts.language = locale
                            tts.setSpeechRate(speechRate)
                            val pitch = if (voiceGender == "Male") (speechPitch - 0.25f).coerceAtLeast(0.65f) else speechPitch
                            tts.setPitch(pitch)
                            tts.speak(scriptText, TextToSpeech.QUEUE_FLUSH, null, "vs_preview")
                        }
                    )
                }
            }
        }

        // BGM & SFX Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BACKGROUND MUSIC & SFX PRESETS", color = VsTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Emotional Piano", "Epic Action", "Cheerful Lofi", "Mystery Ambient").forEach { bgm ->
                            FilterChip(selected = selectedBgm == bgm, onClick = { selectedBgm = bgm }, label = { Text(bgm, fontSize = 10.sp) })
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Whoosh", "Sparkle", "Heartbeat", "Thunder", "Pop").forEach { sfx ->
                            FilterChip(selected = selectedSfx == sfx, onClick = { selectedSfx = sfx }, label = { Text(sfx, fontSize = 10.sp) })
                        }
                    }
                }
            }
        }

        // Honest 9:16 Image & Video Animation Queue Card
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VsAmber.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, VsAmber.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("9:16 ANIMATION QUEUE", color = VsAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        StatusBadge(text = "MODEL PENDING", isWorking = false)
                    }
                    Text(
                        "Static image prompts and camera motion presets are NOT actual AI-generated videos. Connect an open-source image/video endpoint in FastAPI to render real clips.",
                        color = VsAmber,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Zoom In", "Pan Left", "Dynamic Push", "Orbit", "Static").forEach { motion ->
                            FilterChip(selected = selectedMotion == motion, onClick = { selectedMotion = motion }, label = { Text(motion, fontSize = 10.sp) })
                        }
                    }
                }
            }
        }
    }
}
