package com.viralstudio.app.ui.screens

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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.data.local.SampleData
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsPurple
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import com.viralstudio.app.ui.viewmodel.GeneratorFormState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    form: GeneratorFormState,
    onTopicChange: (String) -> Unit,
    onCategoryChange: (VideoCategory) -> Unit,
    onLanguageChange: (VideoLanguage) -> Unit,
    onDurationChange: (Int) -> Unit,
    onSaveDraft: () -> Unit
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
                    Text("AI Video Generator", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Save draft to Room DB • Pipeline UI ready", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "DRAFT SAVE", isWorking = true)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = form.topic,
                        onValueChange = onTopicChange,
                        label = { Text("Topic or Story Idea") },
                        placeholder = { Text("E.g. Funny sibling story about Diwali sweets...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Language", color = VsTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = form.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.displayName, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Duration (9:16 Vertical • 30 FPS)", color = VsTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 90).forEach { sec ->
                            FilterChip(
                                selected = form.durationSec == sec,
                                onClick = { onDurationChange(sec) },
                                label = { Text("${sec}s", fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Category", color = VsTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        VideoCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = form.category == cat,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat.shortName, fontSize = 10.sp) }
                            )
                        }
                    }

                    GradientPrimaryButton(
                        text = "Save Project Draft",
                        icon = Icons.Default.Save,
                        onClick = onSaveDraft
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AUTOMATED PIPELINE", color = VsTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        StatusBadge(text = "PHASE 1–4", isWorking = false)
                    }
                    Spacer(Modifier.height(10.dp))
                    SampleData.pipelineSteps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${index + 1}. $step", color = VsTextPrimary, fontSize = 12.sp)
                            Text("Queued", color = VsPurple, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
