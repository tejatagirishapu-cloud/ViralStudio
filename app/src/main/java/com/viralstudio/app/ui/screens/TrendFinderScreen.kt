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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.domain.model.TrendIdea
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsAmber
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCardElevated
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsPurple
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendFinderScreen(
    trends: List<TrendIdea>,
    onUseIdea: (TrendIdea) -> Unit
) {
    val filters = listOf("All", "YouTube Shorts", "Instagram Reels")
    var selectedFilter by remember { mutableStateOf("All") }
    val filtered = if (selectedFilter == "All") trends else trends.filter { it.platform == selectedFilter }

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
                    Text("Trend Finder", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Original ideas inspired by public patterns", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "SAMPLE UI", isWorking = false)
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VsAmber.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, VsAmber.copy(alpha = 0.35f))
            ) {
                Text(
                    "UI Prototype: Displays sample ideas only. Never guarantees virality or copies creators. Live public API sync arrives in Phase 1.",
                    color = VsAmber,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = { selectedFilter = f },
                        label = { Text(f, fontSize = 11.sp) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { idea ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(idea.platform, color = VsCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Score: ${idea.viralPotentialScore}/100", color = VsPurple, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(idea.title, color = VsTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("${idea.category.shortName} • ${idea.recommendedDurationSec}s", color = VsTextSecondary, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(idea.reason, color = VsTextPrimary.copy(alpha = 0.85f), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        idea.hashtags.forEach { tag ->
                            Text(tag, color = VsCyan, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onUseIdea(idea) },
                        colors = ButtonDefaults.buttonColors(containerColor = VsCardElevated),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Use Idea in Generator", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
