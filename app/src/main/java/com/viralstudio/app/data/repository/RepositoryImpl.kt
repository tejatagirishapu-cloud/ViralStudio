package com.viralstudio.app.data.repository

import com.viralstudio.app.data.local.LocalStoryGenerator
import com.viralstudio.app.data.local.ProjectDao
import com.viralstudio.app.data.local.ProjectEntity
import com.viralstudio.app.data.local.SampleData
import com.viralstudio.app.data.local.SettingsDataStore
import com.viralstudio.app.data.local.StoryDao
import com.viralstudio.app.data.local.StoryEntity
import com.viralstudio.app.data.remote.ViralStudioApiClient
import com.viralstudio.app.domain.model.AppSettings
import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.domain.model.StoryScene
import com.viralstudio.app.domain.model.TrendIdea
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.domain.model.VideoProject
import com.viralstudio.app.domain.repository.ProjectRepository
import com.viralstudio.app.domain.repository.SettingsRepository
import com.viralstudio.app.domain.repository.StoryRepository
import com.viralstudio.app.domain.repository.TrendRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class ProjectRepositoryImpl(
    private val dao: ProjectDao,
    private val storyDao: StoryDao
) : ProjectRepository {
    override fun observeProjects(): Flow<List<VideoProject>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun saveProject(project: VideoProject): Long =
        dao.insert(project.toEntity())

    override suspend fun saveProjectWithStory(project: VideoProject, story: GeneratedStory): Long {
        val projectId = dao.insert(project.copy(sceneCount = story.scenes.size, status = "Script Ready").toEntity())
        storyDao.insert(story.toEntity(projectId))
        return projectId
    }

    override suspend fun getStoryForProject(projectId: Long): GeneratedStory? =
        storyDao.getByProjectId(projectId)?.toDomain()

    override suspend fun deleteProject(projectId: Long) {
        storyDao.deleteByProjectId(projectId)
        dao.deleteById(projectId)
    }

    override suspend fun seedInitialSamplesIfEmpty() {
        if (dao.count() == 0) {
            SampleData.initialSampleProjects.forEach { sample ->
                val story = LocalStoryGenerator.generate(sample.title, sample.category, sample.language, sample.durationSec)
                saveProjectWithStory(sample, story)
            }
        }
    }

    private fun ProjectEntity.toDomain() = VideoProject(
        id = id,
        title = title,
        category = VideoCategory.entries.find { it.id == categoryId } ?: VideoCategory.CARTOON_3D,
        language = VideoLanguage.entries.find { it.code == languageCode } ?: VideoLanguage.TELUGU,
        durationSec = durationSec,
        sceneCount = sceneCount,
        status = status,
        isSample = isSample,
        createdAtMillis = createdAtMillis
    )

    private fun VideoProject.toEntity() = ProjectEntity(
        id = id,
        title = title,
        categoryId = category.id,
        languageCode = language.code,
        durationSec = durationSec,
        sceneCount = sceneCount,
        status = status,
        isSample = isSample,
        createdAtMillis = createdAtMillis
    )

    private fun GeneratedStory.toEntity(projectId: Long): StoryEntity {
        val arr = JSONArray()
        scenes.forEach { sc ->
            arr.put(
                JSONObject()
                    .put("scene_number", sc.sceneNumber)
                    .put("duration_sec", sc.durationSec)
                    .put("camera_angle", sc.cameraAngle)
                    .put("emotion", sc.emotion)
                    .put("dialogue", sc.dialogue)
                    .put("visual_description", sc.visualDescription)
            )
        }
        return StoryEntity(
            projectId = projectId,
            title = title,
            categoryId = category.id,
            languageCode = language.code,
            durationSec = durationSec,
            hook = hook,
            fullStory = fullStory,
            scenesJson = arr.toString(),
            endingCta = endingCta,
            sourceLabel = sourceLabel
        )
    }

    private fun StoryEntity.toDomain(): GeneratedStory {
        val arr = JSONArray(scenesJson)
        val scenes = (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            StoryScene(
                sceneNumber = obj.optInt("scene_number", i + 1),
                durationSec = obj.optInt("duration_sec", 10),
                cameraAngle = obj.optString("camera_angle"),
                emotion = obj.optString("emotion"),
                dialogue = obj.optString("dialogue"),
                visualDescription = obj.optString("visual_description")
            )
        }
        return GeneratedStory(
            id = id,
            projectId = projectId,
            title = title,
            category = VideoCategory.entries.find { it.id == categoryId } ?: VideoCategory.CARTOON_3D,
            language = VideoLanguage.entries.find { it.code == languageCode } ?: VideoLanguage.TELUGU,
            durationSec = durationSec,
            hook = hook,
            fullStory = fullStory,
            scenes = scenes,
            endingCta = endingCta,
            sourceLabel = sourceLabel
        )
    }
}

class TrendRepositoryImpl(private val apiClient: ViralStudioApiClient) : TrendRepository {
    override suspend fun fetchTrends(settings: AppSettings, platformFilter: String?): List<TrendIdea> {
        if (!settings.localOnlyMode && settings.backendBaseUrl.isNotBlank()) {
            runCatching { apiClient.fetchTrends(settings.backendBaseUrl, platformFilter) }
                .onSuccess { if (it.isNotEmpty()) return it }
        }
        return SampleData.prototypeTrends
    }
}

class StoryRepositoryImpl(private val apiClient: ViralStudioApiClient) : StoryRepository {
    override suspend fun generateStory(
        topic: String,
        category: VideoCategory,
        language: VideoLanguage,
        durationSec: Int,
        settings: AppSettings
    ): GeneratedStory {
        if (!settings.localOnlyMode && settings.backendBaseUrl.isNotBlank()) {
            runCatching {
                apiClient.generateStory(settings.backendBaseUrl, topic, category, language, durationSec)
            }.onSuccess { return it }
        }
        return LocalStoryGenerator.generate(topic, category, language, durationSec)
    }
}

class SettingsRepositoryImpl(private val dataStore: SettingsDataStore) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> = dataStore.settingsFlow
    override suspend fun updateSettings(settings: AppSettings) = dataStore.save(settings)
}
