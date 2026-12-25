package com.viralstudio.app.domain.pipeline

object AutoVideoPipeline {

    fun buildSrt(plan: List<AutoVoiceScenePlan>): String {
        return plan.joinToString(separator = "\n\n") { sc ->
            "${sc.sceneNumber}\n${formatSrtTime(sc.startSec)} --> ${formatSrtTime(sc.endSec)}\n${sc.dialogue}"
        }
    }

    fun buildFfmpegCommand(plan: List<AutoVoiceScenePlan>, outputFile: String = "viral_studio_output.mp4"): String {
        val inputs = plan.joinToString(" ") { "-loop 1 -t ${it.durationSec} -i scene_${it.sceneNumber}.png" }
        return "ffmpeg $inputs -i voiceover_mix.wav -i bgm_soft.mp3 " +
            "-filter_complex \"scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,fps=30,subtitles=captions.srt\" " +
            "-c:v libx264 -pix_fmt yuv420p -c:a aac -shortest $outputFile"
    }

    private fun formatSrtTime(sec: Int): String {
        val h = sec / 3600
        val m = (sec % 3600) / 60
        val s = sec % 60
        return "%02d:%02d:%02d,000".format(h, m, s)
    }
}
