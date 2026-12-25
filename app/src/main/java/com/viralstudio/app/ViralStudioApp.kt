package com.viralstudio.app

import android.app.Application
import com.viralstudio.app.data.local.SettingsDataStore
import com.viralstudio.app.data.local.ViralStudioDatabase
import com.viralstudio.app.data.remote.ViralStudioApiClient
import com.viralstudio.app.data.repository.CharacterRepositoryImpl
import com.viralstudio.app.data.repository.ProjectRepositoryImpl
import com.viralstudio.app.data.repository.SettingsRepositoryImpl
import com.viralstudio.app.data.repository.StoryRepositoryImpl
import com.viralstudio.app.data.repository.TrendRepositoryImpl

class ViralStudioApp : Application() {
    lateinit var projectRepository: ProjectRepositoryImpl
        private set
    lateinit var trendRepository: TrendRepositoryImpl
        private set
    lateinit var storyRepository: StoryRepositoryImpl
        private set
    lateinit var characterRepository: CharacterRepositoryImpl
        private set
    lateinit var settingsRepository: SettingsRepositoryImpl
        private set

    override fun onCreate() {
        super.onCreate()
        val database = ViralStudioDatabase.getInstance(this)
        val apiClient = ViralStudioApiClient()
        projectRepository = ProjectRepositoryImpl(database.projectDao(), database.storyDao())
        trendRepository = TrendRepositoryImpl(apiClient)
        storyRepository = StoryRepositoryImpl(apiClient)
        characterRepository = CharacterRepositoryImpl(database.characterDao())
        settingsRepository = SettingsRepositoryImpl(SettingsDataStore(this))
    }
}
