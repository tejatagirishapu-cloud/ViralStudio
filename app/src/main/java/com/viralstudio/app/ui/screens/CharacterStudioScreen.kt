package com.viralstudio.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viralstudio.app.data.local.ReferenceImageStorage
import com.viralstudio.app.domain.model.CharacterProfile
import com.viralstudio.app.ui.components.GradientPrimaryButton
import com.viralstudio.app.ui.components.StatusBadge
import com.viralstudio.app.ui.theme.VsBorder
import com.viralstudio.app.ui.theme.VsCard
import com.viralstudio.app.ui.theme.VsCyan
import com.viralstudio.app.ui.theme.VsPurple
import com.viralstudio.app.ui.theme.VsTextPrimary
import com.viralstudio.app.ui.theme.VsTextSecondary
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterStudioScreen(
    characters: List<CharacterProfile>,
    onSaveCharacter: (CharacterProfile) -> Unit,
    onToggleLock: (Long, Boolean) -> Unit,
    onDeleteCharacter: (Long) -> Unit
) {
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Lead Character") }
    var faceTraits by remember { mutableStateOf("") }
    var hairstyle by remember { mutableStateOf("") }
    var clothing by remember { mutableStateOf("") }
    var accessories by remember { mutableStateOf("") }
    var artStyle by remember { mutableStateOf("3D Cartoon Animation") }
    var refPath by remember { mutableStateOf("") }

    var selectedId by remember { mutableStateOf<Long?>(null) }
    var testPose by remember { mutableStateOf("Standing") }
    var testEmotion by remember { mutableStateOf("Warm Smile") }
    var testAngle by remember { mutableStateOf("Medium Shot") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching { ReferenceImageStorage.copyToInternal(context, uri) }
                .onSuccess {
                    refPath = it
                    Toast.makeText(context, "Reference image attached", Toast.LENGTH_SHORT).show()
                }
        }
    }

    val selectedChar = characters.find { it.id == selectedId } ?: characters.firstOrNull()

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
                    Text("Character Studio", color = VsTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("Identity lock • Reusable across scenes", color = VsTextSecondary, fontSize = 12.sp)
                }
                Button(onClick = { showForm = !showForm }) {
                    Text(if (showForm) "Close" else "+ New", fontSize = 12.sp)
                }
            }
        }

        if (showForm) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VsCard),
                    border = BorderStroke(1.dp, VsPurple.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (refPath.isBlank()) "Attach Reference Photo (Gallery)" else "Reference Photo Attached ✓", fontSize = 12.sp)
                        }
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Character Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (e.g. Hero, Younger Sister)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = faceTraits, onValueChange = { faceTraits = it }, label = { Text("Facial Identity Traits") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = hairstyle, onValueChange = { hairstyle = it }, label = { Text("Hairstyle (locked)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = clothing, onValueChange = { clothing = it }, label = { Text("Clothing & Colors (locked)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = accessories, onValueChange = { accessories = it }, label = { Text("Accessories (optional)") }, modifier = Modifier.fillMaxWidth())

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("3D Cartoon Animation", "Anime", "Cinematic Realism").forEach { style ->
                                FilterChip(selected = artStyle == style, onClick = { artStyle = style }, label = { Text(style, fontSize = 10.sp) })
                            }
                        }

                        GradientPrimaryButton(
                            text = "Save & Lock Character Seed",
                            icon = Icons.Default.Add,
                            onClick = {
                                if (name.isBlank() || hairstyle.isBlank() || clothing.isBlank()) {
                                    Toast.makeText(context, "Enter name, hairstyle & clothing", Toast.LENGTH_SHORT).show()
                                    return@GradientPrimaryButton
                                }
                                val seed = (100000L..999999L).random()
                                onSaveCharacter(
                                    CharacterProfile(
                                        name = name.trim(),
                                        role = role.trim().ifBlank { "Lead Character" },
                                        artStyle = artStyle,
                                        faceTraits = faceTraits.trim().ifBlank { "Match reference photo identity exactly" },
                                        hairstyle = hairstyle.trim(),
                                        clothing = clothing.trim(),
                                        accessories = accessories.trim(),
                                        referenceImagePath = refPath,
                                        seedNumber = seed,
                                        isLocked = true
                                    )
                                )
                                name = ""; faceTraits = ""; hairstyle = ""; clothing = ""; accessories = ""; refPath = ""
                                showForm = false
                                Toast.makeText(context, "Saved with Seed #$seed", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        items(characters, key = { it.id }) { ch ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VsCard),
                border = BorderStroke(1.dp, if (selectedChar?.id == ch.id) VsCyan else VsBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { selectedId = ch.id }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val bitmap = remember(ch.referenceImagePath) {
                        if (ch.referenceImagePath.isNotBlank() && File(ch.referenceImagePath).exists()) {
                            BitmapFactory.decodeFile(ch.referenceImagePath)
                        } else null
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = ch.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Icon(Icons.Default.Person, contentDescription = null, tint = VsPurple, modifier = Modifier.size(36.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(ch.name, color = VsTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            StatusBadge(text = if (ch.isLocked) "LOCKED" else "OPEN", isWorking = ch.isLocked)
                        }
                        Text("${ch.role} • Seed #${ch.seedNumber}", color = VsTextSecondary, fontSize = 11.sp)
                        Text(ch.clothing, color = VsCyan, fontSize = 10.sp)
                    }

                    IconButton(onClick = { onToggleLock(ch.id, !ch.isLocked) }) {
                        Icon(if (ch.isLocked) Icons.Default.Lock else Icons.Default.LockOpen, contentDescription = "Toggle Lock", tint = VsCyan)
                    }
                    IconButton(onClick = { onDeleteCharacter(ch.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = VsTextSecondary)
                    }
                }
            }
        }

        if (selectedChar != null) {
            item {
                val prompt = selectedChar.buildLockedScenePrompt(testPose, testEmotion, testAngle)
                Card(
                    colors = CardDefaults.cardColors(containerColor = VsCard),
                    border = BorderStroke(1.dp, VsPurple.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("PROMPT TESTER: ${selectedChar.name.uppercase()}", color = VsCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Locked Character Prompt", prompt))
                                Toast.makeText(context, "Locked prompt copied!", Toast.LENGTH_SHORT).show()
                            }) { Text("Copy", fontSize = 10.sp) }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Standing", "Waving", "Running").forEach { p ->
                                FilterChip(selected = testPose == p, onClick = { testPose = p }, label = { Text(p, fontSize = 10.sp) })
                            }
                            listOf("Warm Smile", "Surprised", "Emotional").forEach { e ->
                                FilterChip(selected = testEmotion == e, onClick = { testEmotion = e }, label = { Text(e, fontSize = 10.sp) })
                            }
                            listOf("Close-Up", "Medium Shot", "Wide Shot").forEach { a ->
                                FilterChip(selected = testAngle == a, onClick = { testAngle = a }, label = { Text(a, fontSize = 10.sp) })
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(prompt, color = VsTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
