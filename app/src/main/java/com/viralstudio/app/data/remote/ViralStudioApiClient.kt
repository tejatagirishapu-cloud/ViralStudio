package com.viralstudio.app.data.remote

import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.domain.model.StoryScene
import com.viralstudio.app.domain.model.TrendIdea
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ViralStudioApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun fetchTrends(baseUrl: String, platform: String?): List<TrendIdea> =
        withContext(Dispatchers.IO) {
            val cleanBase = baseUrl.trimEnd('/')
            val query = if (!platform.isNullOrBlank() && platform != "All") "?platform=$platform" else ""
            val req = Request.Builder()
                .url("$cleanBase/api/v1/trends$query")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Trend API failed: ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val arr = JSONObject(body).optJSONArray("trends") ?: JSONArray()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val catId = obj.optString("category_id", "3d_cartoon")
                        val tagsArr = obj.optJSONArray("hashtags") ?: JSONArray()
                        val tags = (0 until tagsArr.length()).map { tagsArr.getString(it) }
                        add(
                            TrendIdea(
                                id = obj.optString("id", "live_$i"),
                                platform = obj.optString("platform", "YouTube Shorts"),
                                category = VideoCategory.entries.find { it.id == catId } ?: VideoCategory.CARTOON_3D,
                                title = obj.optString("title"),
                                suggestedTitle = obj.optString("suggested_title", obj.optString("title")),
                                description = obj.optString("description", ""),
                                viralPotentialScore = obj.optInt("viral_potential_score", 80),
                                recommendedDurationSec = obj.optInt("recommended_duration_sec", 45),
                                reason = obj.optString("reason", ""),
                                hashtags = tags,
                                sourceLabel = obj.optString("source", "Live Backend")
                            )
                        )
                    }
                }
            }
        }

    suspend fun generateStory(
        baseUrl: String,
        topic: String,
        category: VideoCategory,
        language: VideoLanguage,
        durationSec: Int
    ): GeneratedStory = withContext(Dispatchers.IO) {
        val cleanBase = baseUrl.trimEnd('/')
        val payload = JSONObject()
            .put("topic", topic)
            .put("category_id", category.id)
            .put("category_name", category.fullName)
            .put("language", language.displayName)
            .put("duration_sec", durationSec)

        val req = Request.Builder()
            .url("$cleanBase/api/v1/story/generate")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Story API failed: ${resp.code}")
            val obj = JSONObject(resp.body?.string().orEmpty())
            val scenesArr = obj.optJSONArray("scenes") ?: JSONArray()
            val scenes = (0 until scenesArr.length()).map { i ->
                val sc = scenesArr.getJSONObject(i)
                StoryScene(
                    sceneNumber = sc.optInt("scene_number", i + 1),
                    durationSec = sc.optInt("duration_sec", 10),
                    cameraAngle = sc.optString("camera_angle", "Medium Shot"),
                    emotion = sc.optString("emotion", "Expressive"),
                    dialogue = sc.optString("dialogue", ""),
                    visualDescription = sc.optString("visual_description", "")
                )
            }
            GeneratedStory(
                title = obj.optString("title", topic),
                category = category,
                language = language,
                durationSec = durationSec,
                hook = obj.optString("hook", ""),
                fullStory = obj.optString("full_story", ""),
                scenes = scenes,
                endingCta = obj.optString("ending_cta", ""),
                sourceLabel = obj.optString("source", "FastAPI Backend")
            )
        }
    }
}
