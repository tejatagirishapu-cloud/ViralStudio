package com.viralstudio.app.domain.repository

import com.viralstudio.app.domain.model.AppSettings
import com.viralstudio.app.domain.model.CharacterProfile
import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.domain.model.TrendIdea
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.domain.model.VideoProject
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeProjects(): Flow<List<VideoProject>>
    suspend fun saveProject(project: VideoProject): Long
    suspend fun saveProjectWithStory(project: VideoProject, story: GeneratedStory): Long
    suspend fun getStoryForProject(projectId: Long): GeneratedStory?
    suspend fun deleteProject(projectId: Long)
    suspend fun seedInitialSamplesIfEmpty()
}

interface TrendRepository {
    suspend fun fetchTrends(settings: AppSettings, platformFilter: String? = null): List<TrendIdea>
}

interface StoryRepository {
    suspend fun generateStory(
        topic: String,
        category: VideoCategory,
        language: VideoLanguage,
        durationSec: Int,
        settings: AppSettings
    ): GeneratedStory
}

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun updateSettings(settings: AppSettings)
}


interface CharacterRepository {
    fun observeCharacters(): Flow<List<CharacterProfile>>
    suspend fun saveCharacter(character: CharacterProfile): Long
    suspend fun toggleLock(characterId: Long, locked: Boolean)
    suspend fun deleteCharacter(characterId: Long)
    suspend fun seedSamplesIfEmpty()
}
