package com.viralstudio.app.data.export

import com.viralstudio.app.domain.model.StoryScene

object SrtSubtitleGenerator {
    fun generate(scenes: List<StoryScene>): String {
        var elapsed = 0
        return scenes.joinToString("\n\n") { sc ->
            val start = formatTimestamp(elapsed)
            elapsed += sc.durationSec.coerceAtLeast(1)
            val end = formatTimestamp(elapsed)
            "${sc.sceneNumber}\n$start --> $end\n${sc.dialogue.trim()}"
        }
    }

    private fun formatTimestamp(totalSeconds: Int): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return "%02d:%02d:%02d,000".format(h, m, s)
    }
}
