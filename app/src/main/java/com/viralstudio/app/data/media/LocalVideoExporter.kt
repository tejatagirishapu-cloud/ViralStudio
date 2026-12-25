package com.viralstudio.app.data.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class VideoSceneClip(
    val sceneNumber: Int,
    val title: String,
    val subtitleLine: String,
    val durationSec: Int = 3
)

object LocalVideoExporter {
    /**
     * Generates a real playable 9:16 vertical H.264 MP4 storyboard video directly on-device
     * using Android MediaCodec + MediaMuxer (₹0, zero external native binaries, saves to Gallery).
     */
    suspend fun exportStoryboardMp4(
        context: Context,
        projectTitle: String,
        scenes: List<VideoSceneClip>,
        width: Int = 720,
        height: Int = 1280,
        fps: Int = 30,
        burnSubtitles: Boolean = true,
        onProgress: (Float) -> Unit
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val mime = MediaFormat.MIMETYPE_VIDEO_AVC
            val format = MediaFormat.createVideoFormat(mime, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, if (width >= 1080) 4_000_000 else 2_500_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val tmpFile = File(context.cacheDir, "vs_export_${System.currentTimeMillis()}.mp4")
            val encoder = MediaCodec.createEncoderByType(mime)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            val muxer = MediaMuxer(tmpFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            val safeScenes = if (scenes.isNotEmpty()) scenes else listOf(
                VideoSceneClip(1, projectTitle, "Created with Viral Studio", 3)
            )
            val totalFrames = safeScenes.sumOf { it.durationSec * fps }.coerceAtLeast(fps)
            var renderedFrames = 0

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FDE047")
                textAlign = Paint.Align.CENTER
                textSize = width * 0.042f
            }

            val bgColors = listOf(
                Pair("#3B1D7A", "#0D4B7A"),
                Pair("#581C87", "#1E3A8A"),
                Pair("#0F766E", "#312E81")
            )

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) encoder.signalEndOfInputStream()
                while (true) {
                    val outIdx = encoder.dequeueOutputBuffer(bufferInfo, 10_000)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            trackIndex = muxer.addTrack(encoder.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                        outIdx >= 0 -> {
                            val encoded = encoder.getOutputBuffer(outIdx) ?: break
                            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerStarted) {
                                encoded.position(bufferInfo.offset)
                                encoded.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encoded, bufferInfo)
                            }
                            encoder.releaseOutputBuffer(outIdx, false)
                            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                        }
                    }
                }
            }

            safeScenes.forEachIndexed { idx, scene ->
                val colors = bgColors[idx % bgColors.size]
                val framesInScene = scene.durationSec * fps
                for (f in 0 until framesInScene) {
                    val localT = f.toFloat() / framesInScene.coerceAtLeast(1)
                    val canvas: Canvas = inputSurface.lockCanvas(null)
                    try {
                        paint.shader = LinearGradient(
                            0f, 0f, width.toFloat(), height.toFloat(),
                            Color.parseColor(colors.first), Color.parseColor(colors.second),
                            Shader.TileMode.CLAMP
                        )
                        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                        paint.shader = null

                        // Ken Burns zoom badge
                        val scale = 1f + localT * 0.14f
                        canvas.save()
                        canvas.translate(width / 2f, height * 0.43f)
                        canvas.scale(scale, scale)
                        paint.color = Color.argb(65, 139, 92, 246)
                        canvas.drawCircle(0f, 0f, width * 0.22f, paint)
                        textPaint.textSize = width * 0.12f
                        canvas.drawText("VS", 0f, width * 0.04f, textPaint)
                        canvas.restore()

                        // Scene title
                        textPaint.textSize = width * 0.055f
                        canvas.drawText("SCENE ${scene.sceneNumber}", width / 2f, height * 0.12f, textPaint)
                        textPaint.textSize = width * 0.06f
                        canvas.drawText(projectTitle.take(28), width / 2f, height * 0.66f, textPaint)

                        // Burned-in subtitles
                        if (burnSubtitles) {
                            paint.color = Color.argb(190, 8, 9, 17)
                            canvas.drawRect(width * 0.06f, height * 0.78f, width * 0.94f, height * 0.89f, paint)
                            canvas.drawText(scene.subtitleLine.take(36), width / 2f, height * 0.845f, subPaint)
                        }
                    } finally {
                        inputSurface.unlockCanvasAndPost(canvas)
                    }
                    drainEncoder(false)
                    renderedFrames++
                    onProgress(renderedFrames.toFloat() / totalFrames.toFloat())
                }
            }

            drainEncoder(true)
            encoder.stop()
            encoder.release()
            inputSurface.release()
            if (muxerStarted) muxer.stop()
            muxer.release()

            // Save directly to Realme GT 7T Gallery (Movies/ViralStudio)
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "ViralStudio_${System.currentTimeMillis()}.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/ViralStudio")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create MediaStore entry")
            context.contentResolver.openOutputStream(uri)?.use { out ->
                tmpFile.inputStream().use { inp -> inp.copyTo(out) }
            }
            tmpFile.delete()
            uri
        }
    }
}
