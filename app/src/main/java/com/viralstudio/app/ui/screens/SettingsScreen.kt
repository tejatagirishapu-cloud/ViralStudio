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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.domain.model.AppSettings
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit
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
                    Text("Settings", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Persisted locally via DataStore", color = VsTextSecondary, fontSize = 12.sp)
                }
                StatusBadge(text = "WORKING", isWorking = true)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, VsBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Default Language", color = VsTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = settings.defaultLanguage == lang,
                                onClick = { onUpdateSettings(settings.copy(defaultLanguage = lang)) },
                                label = { Text(lang.displayName, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Local-Only Prototype Mode", color = VsTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("No paid APIs or billing required", color = VsTextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = settings.localOnlyMode,
                            onCheckedChange = { onUpdateSettings(settings.copy(localOnlyMode = it)) }
                        )
                    }

                    OutlinedTextField(
                        value = settings.backendBaseUrl,
                        onValueChange = { onUpdateSettings(settings.copy(backendBaseUrl = it)) },
                        label = { Text("FastAPI Backend URL (Phase 1+)") },
                        placeholder = { Text("https://your-server.example") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Security rule: Never hardcode secret API keys inside the Android APK.",
                        color = VsTextSecondary,
                        fontSize = 10.sp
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow("App Name", "Viral Studio")
                    InfoRow("Package", "com.viralstudio.app")
                    InfoRow("Min / Target SDK", "API 26 / API 35")
                    InfoRow("Device", "Realme GT 7T")
                    InfoRow("Budget", "₹0 (Free & Open Source)")
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = VsTextSecondary, fontSize = 12.sp)
        Text(value, color = VsTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
