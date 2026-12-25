package com.viralstudio.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsAmber
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsPurple
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import com.viralstudio.app.ui.viewmodel.StoryFormState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryGeneratorScreen(
    form: StoryFormState,
    story: GeneratedStory?,
    isBusy: Boolean,
    onTopicChange: (String) -> Unit,
    onCategoryChange: (VideoCategory) -> Unit,
    onLanguageChange: (VideoLanguage) -> Unit,
    onDurationChange: (Int) -> Unit,
    onGenerate: () -> Unit,
    onSaveStory: () -> Unit
) {
    val context = LocalContext.current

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
                    Text("Story Generator", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Hook • Scenes • Dialogue • Camera • CTA", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "PHASE 1", isWorking = true)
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
                        value = form.topic,
                        onValueChange = onTopicChange,
                        label = { Text("Story Topic or Idea") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = form.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.displayName, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 45, 60, 90).forEach { sec ->
                            FilterChip(
                                selected = form.durationSec == sec,
                                onClick = { onDurationChange(sec) },
                                label = { Text("${sec}s", fontSize = 11.sp) }
                            )
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VideoCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = form.category == cat,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat.shortName, fontSize = 10.sp) }
                            )
                        }
                    }

                    if (isBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = VsCyan)
                    }

                    GradientPrimaryButton(
                        text = if (isBusy) "Generating Script..." else "Generate Scene-by-Scene Script",
                        icon = Icons.Default.AutoAwesome,
                        onClick = onGenerate
                    )
                }
            }
        }

        if (story != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VsCard),
                    border = BorderStroke(1.dp, VsPurple.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(story.sourceLabel, color = VsCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val formatted = buildString {
                                        appendLine("${story.title} (${story.language.displayName})")
                                        appendLine("HOOK: ${story.hook}")
                                        appendLine("STORY: ${story.fullStory}")
                                        story.scenes.forEach {
                                            appendLine("Scene ${it.sceneNumber} (${it.durationSec}s | ${it.cameraAngle} | ${it.emotion})")
                                            appendLine("Dialogue: ${it.dialogue}")
                                            appendLine("Visual: ${it.visualDescription}")
                                        }
                                        appendLine("CTA: ${story.endingCta}")
                                    }
                                    cm.setPrimaryClip(ClipData.newPlainText("Viral Studio Script", formatted))
                                    Toast.makeText(context, "Script copied!", Toast.LENGTH_SHORT).show()
                                }) {
                                    Text("Copy", fontSize = 11.sp)
                                }
                                Button(onClick = onSaveStory) {
                                    Text("Save", fontSize = 11.sp)
                                }
                            }
                        }

                        Text("OPENING HOOK", color = VsPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(story.hook, color = VsTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(story.fullStory, color = VsTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            items(story.scenes, key = { it.sceneNumber }) { sc ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = VsCard),
                    border = BorderStroke(1.dp, VsBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SCENE ${sc.sceneNumber} • ${sc.durationSec}s", color = VsCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(sc.cameraAngle, color = VsPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text("Emotion: ${sc.emotion}", color = VsAmber, fontSize = 11.sp)
                        Text(sc.dialogue, color = VsTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("Visual: ${sc.visualDescription}", color = VsTextSecondary, fontSize = 11.sp)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VsCyan.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, VsCyan.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ENDING & CALL TO ACTION", color = VsCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(story.endingCta, color = VsTextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
