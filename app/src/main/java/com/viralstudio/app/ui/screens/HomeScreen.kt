package com.viralstudio.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.R
import com.viralstudio.app.data.local.SampleData
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsPurple
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary

@Composable
fun HomeScreen(
    onStartCreate: () -> Unit,
    onCategoryClick: (VideoCategory) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.viral_studio_logo),
                        contentDescription = "Viral Studio Icon",
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text("Viral Studio", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("CREATE. ANIMATE. GO VIRAL.", color = VsCyan, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.2.sp)
                    }
                }
                StatusBadge(text = "PHASE 0", isWorking = true)
            }
        }

        // Hero Banner
        item(span = { GridItemSpan(2) }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VsPurple.copy(alpha = 0.4f)),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(VsPurple.copy(alpha = 0.24f), VsCyan.copy(alpha = 0.14f))
                        ),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ONE-TAP WORKFLOW • 9:16 VERTICAL", color = VsCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Turn an idea into an animated story", color = VsTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Telugu, English & Hindi support. AI engines connect in Phase 1+.", color = VsTextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = "Start New Video Project",
                        icon = Icons.Default.AutoAwesome,
                        onClick = onStartCreate
                    )
                }
            }
        }

        // Studio Modules
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("STUDIO MODULES", color = VsTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                StatusBadge(text = "ROADMAP", isWorking = false)
            }
        }
        items(SampleData.studioModules) { module ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(module.name, color = VsTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(module.phaseLabel, color = VsTextSecondary, fontSize = 10.sp)
                }
            }
        }

        // Categories Header
        item(span = { GridItemSpan(2) }) {
            Text(
                "VIDEO CATEGORIES (${VideoCategory.entries.size})",
                color = VsTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // All 15 Categories
        items(VideoCategory.entries) { category ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.clickable { onCategoryClick(category) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Icon(
                        imageVector = Icons.Default.MovieCreation,
                        contentDescription = null,
                        tint = VsPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = category.shortName,
                        color = VsTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
