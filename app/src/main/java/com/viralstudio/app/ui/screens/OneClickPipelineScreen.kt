package com.viralstudio.app.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsAmber
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

@Composable
fun OneClickPipelineScreen(backendBaseUrl: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

        var script by remember {
        mutableStateOf(
            "ఒక చిన్న ఆలోచన జీవితాన్ని మార్చేస్తుంది.\n" +
                "అన్నయ్య తన చెల్లెలి కోసం 100 రోజులు డబ్బులు దాచాడు.\n" +
                "పుట్టినరోజు నాడు ఆ బహుమతి చూసి చెల్లెలి కళ్లలో ఆనందం నిండింది."
        )
        }
        
    
    var language by remember { mutableStateOf(VideoLanguage.TELUGU) }
    var voiceGender by remember { mutableStateOf("Female") }
    var resolution by remember { mutableStateOf("1080x1920") }
    var burnSubtitles by remember { mutableStateOf(true) }
    var isRendering by remember { mutableStateOf(false) }
    var downloadUrl by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf("Paste your script & tap Render Best-Quality MP4.") }

    val client = remember {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .build()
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
                    Text("Script → Video", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Phase 5 • 1080×1920 30 FPS • edge-tts + FFmpeg", color = VsTextSecondary, fontSize = 11.sp)
                }
                StatusBadge(text = "PHASE 5", isWorking = true)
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
                        value = script,
                        onValueChange = { script = it },
                        label = { Text("Paste Complete Script (1 Line = 1 Scene)") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { language = lang },
                                label = { Text(lang.displayName, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Female", "Male").forEach { g ->
                            FilterChip(selected = voiceGender == g, onClick = { voiceGender = g }, label = { Text("$g Voice", fontSize = 11.sp) })
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("1080x1920", "720x1280").forEach { res ->
                            FilterChip(selected = resolution == res, onClick = { resolution = res }, label = { Text(res, fontSize = 11.sp) })
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Burn-in Subtitles (.SRT)", color = VsTextPrimary, fontSize = 12.sp)
                        Switch(checked = burnSubtitles, onCheckedChange = { burnSubtitles = it })
                    }

                    if (isRendering) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = VsCyan)
                    }

                    GradientPrimaryButton(
                        text = if (isRendering) "Rendering Audio + Video..." else "Render Best-Quality MP4",
                        icon = Icons.Default.MovieCreation,
                        onClick = {
                            val cleanBase = backendBaseUrl.trimEnd('/')
                            if (cleanBase.isBlank()) {
                                statusText = "Add your FastAPI backend URL in Settings first to render MP4 via edge-tts + FFmpeg."
                                Toast.makeText(context, "Set Backend URL in Settings first", Toast.LENGTH_LONG).show()
                                return@GradientPrimaryButton
                            }
                            scope.launch {
                                isRendering = true
                                statusText = "Sending script to FastAPI renderer (edge-tts + FFmpeg)..."
                                val result = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val body = JSONObject()
                                            .put("script", script)
                                            .put("language", language.displayName)
                                            .put("voice_gender", voiceGender)
                                            .put("resolution", resolution)
                                            .put("fps", 30)
                                            .put("burn_subtitles", burnSubtitles)
                                            .toString()
                                            .toRequestBody("application/json; charset=utf-8".toMediaType())
                                        val req = Request.Builder()
                                            .url("$cleanBase/api/v1/pipeline/render")
                                            .post(body)
                                            .build()
                                        client.newCall(req).execute().use { resp ->
                                            if (!resp.isSuccessful) error("HTTP ${resp.code}")
                                            JSONObject(resp.body?.string().orEmpty())
                                        }
                                    }
                                }
                                isRendering = false
                                result.onSuccess { json ->
                                    val rel = json.optString("download_url")
                                    downloadUrl = "$cleanBase$rel"
                                    statusText = "Rendered ${json.optString("resolution")} (${json.optDouble("duration_sec")}s). Tap Download MP4!"
                                }.onFailure { err ->
                                    statusText = "Render failed: ${err.message}"
                                }
                            }
                        }
                    )

                    if (downloadUrl != null) {
                        GradientPrimaryButton(
                            text = "Download MP4 to Movies/ViralStudio",
                            icon = Icons.Default.Download,
                            onClick = {
                                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                val req = DownloadManager.Request(Uri.parse(downloadUrl))
                                    .setTitle("ViralStudio Final Video")
                                    .setDescription("1080x1920 30 FPS MP4")
                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    .setDestinationInExternalPublicDir(
                                        Environment.DIRECTORY_MOVIES,
                                        "ViralStudio/ViralStudio_${System.currentTimeMillis()}.mp4"
                                    )
                                dm.enqueue(req)
                                Toast.makeText(context, "Downloading to Movies/ViralStudio/", Toast.LENGTH_LONG).show()
                            }
                        )
                    }

                    Text(statusText, color = VsAmber, fontSize = 11.sp)
                }
            }
        }
    }
}
