package com.viralstudio.app.data.export

object FfmpegCommandBuilder {
    fun buildExportCommand(
        resolution: String = "1080x1920",
        fps: Int = 30,
        burnSubtitles: Boolean = true,
        bgmVolumePercent: Int = 20,
        outputFileName: String = "viral_studio_export.mp4"
    ): String {
        val dims = resolution.split("x")
        val width = dims.getOrNull(0) ?: "1080"
        val height = dims.getOrNull(1) ?: "1920"
        val vf = buildList {
            add("scale=$width:$height:force_original_content_ratio=increase")
            add("crop=$width:$height")
            add("fps=$fps")
            if (burnSubtitles) add("subtitles=subtitles.srt")
        }.joinToString(",")
        val vol = "%.2f".format(bgmVolumePercent / 100f)
        return "ffmpeg -y -f concat -safe 0 -i scenes.txt -i voiceover.wav -i bgm.mp3 " +
            "-vf \"$vf\" " +
            "-filter_complex \"[2:a]volume=$vol[bgm];[1:a][bgm]amix=inputs=2:duration=first[aout]\" " +
            "-map 0:v -map \"[aout]\" -c:v libx264 -pix_fmt yuv420p -r $fps -c:a aac -shortest $outputFileName"
    }
}
