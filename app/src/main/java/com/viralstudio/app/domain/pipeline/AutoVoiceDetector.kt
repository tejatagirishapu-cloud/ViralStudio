package com.viralstudio.app.domain.pipeline

import com.viralstudio.app.domain.model.VideoLanguage

data class AutoVoiceScenePlan(
    val sceneNumber: Int,
    val startSec: Int,
    val endSec: Int,
    val durationSec: Int,
    val language: VideoLanguage,
    val voiceGender: String,
    val emotionLabel: String,
    val speechRate: Float,
    val speechPitch: Float,
    val dialogue: String
)

object AutoVoiceDetector {

    fun detectLanguage(text: String): VideoLanguage {
        if (text.any { it in '\u0C00'..'\u0C7F' }) return VideoLanguage.TELUGU
        if (text.any { it in '\u0900'..'\u097F' }) return VideoLanguage.HINDI
        return VideoLanguage.ENGLISH
    }

    fun detectGender(line: String): String {
        val low = line.lowercase()
        val femaleTokens = listOf("ananya", "sister", "she", "girl", "mom", "mother", "అక్క", "చెల్లి", "అమ్మ", "बहन", "दीदी", "माँ")
        val maleTokens = listOf("rohan", "brother", "he", "boy", "dad", "father", "అన్న", "తమ్ముడు", "నాన్న", "भाई", "भैया", "पापा")
        return when {
            femaleTokens.any { low.contains(it) } -> "Female"
            maleTokens.any { low.contains(it) } -> "Male"
            else -> "Narrator"
        }
    }

    fun detectPlanFromScript(scriptText: String): List<AutoVoiceScenePlan> {
        val detectedLang = detectLanguage(scriptText)
        val lines = scriptText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        var cursor = 0

        return lines.mapIndexed { idx, line ->
            val durRegex = Regex("""(\d+)\s*s""", RegexOption.IGNORE_CASE)
            val duration = durRegex.find(line)?.groupValues?.get(1)?.toIntOrNull()?.coerceAtLeast(3) ?: 8
            val dialogue = if (line.contains(":")) line.substringAfter(":").trim() else line
            val gender = detectGender(line)
            val low = line.lowercase()

            val (emotion, rate, basePitch) = when {
                listOf("surprised", "shock", "excited", "happy").any { low.contains(it) } ->
                    Triple("Excited / Bright", 1.10f, 1.08f)
                listOf("emotional", "sad", "cry", "heart").any { low.contains(it) } ->
                    Triple("Emotional / Soft", 0.90f, 0.98f)
                listOf("horror", "scary", "tense", "angry").any { low.contains(it) } ->
                    Triple("Dramatic / Deep", 0.88f, 0.90f)
                else ->
                    Triple("Warm / Natural", 1.00f, 1.02f)
            }

            val finalPitch = when (gender) {
                "Male" -> (basePitch - 0.22f).coerceAtLeast(0.72f)
                "Female" -> (basePitch + 0.08f).coerceAtMost(1.30f)
                else -> basePitch
            }

            val start = cursor
            val end = cursor + duration
            cursor = end

            AutoVoiceScenePlan(
                sceneNumber = idx + 1,
                startSec = start,
                endSec = end,
                durationSec = duration,
                language = detectedLang,
                voiceGender = gender,
                emotionLabel = emotion,
                speechRate = rate,
                speechPitch = finalPitch,
                dialogue = dialogue
            )
        }
    }
}
