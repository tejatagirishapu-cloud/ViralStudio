package com.viralstudio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viralstudio.app.data.local.SampleData
import com.viralstudio.app.domain.model.AppSettings
import com.viralstudio.app.domain.model.CharacterProfile
import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.domain.model.TrendIdea
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.domain.model.VideoProject
import com.viralstudio.app.domain.repository.CharacterRepository
import com.viralstudio.app.domain.repository.ProjectRepository
import com.viralstudio.app.domain.repository.SettingsRepository
import com.viralstudio.app.domain.repository.StoryRepository
import com.viralstudio.app.domain.repository.TrendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StoryFormState(
    val topic: String = "",
    val category: VideoCategory = VideoCategory.CARTOON_3D,
    val language: VideoLanguage = VideoLanguage.TELUGU,
    val durationSec: Int = 45
)

class MainViewModel(
    private val projectRepository: ProjectRepository,
    private val trendRepository: TrendRepository,
    private val storyRepository: StoryRepository,
    private val characterRepository: CharacterRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val projects: StateFlow<List<VideoProject>> = projectRepository.observeProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val characters: StateFlow<List<CharacterProfile>> = characterRepository.observeCharacters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = settingsRepository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _trends = MutableStateFlow(SampleData.prototypeTrends)
    val trends: StateFlow<List<TrendIdea>> = _trends.asStateFlow()

    private val _storyForm = MutableStateFlow(StoryFormState())
    val storyForm: StateFlow<StoryFormState> = _storyForm.asStateFlow()

    private val _generatedStory = MutableStateFlow<GeneratedStory?>(null)
    val generatedStory: StateFlow<GeneratedStory?> = _generatedStory.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            projectRepository.seedInitialSamplesIfEmpty()
            characterRepository.seedSamplesIfEmpty()
        }
    }

    fun updateTopic(topic: String) { _storyForm.value = _storyForm.value.copy(topic = topic) }
    fun selectCategory(category: VideoCategory) { _storyForm.value = _storyForm.value.copy(category = category) }
    fun selectLanguage(language: VideoLanguage) { _storyForm.value = _storyForm.value.copy(language = language) }
    fun selectDuration(durationSec: Int) { _storyForm.value = _storyForm.value.copy(durationSec = durationSec) }

    fun saveCharacter(profile: CharacterProfile) {
        viewModelScope.launch { characterRepository.saveCharacter(profile) }
    }

    fun toggleCharacterLock(id: Long, locked: Boolean) {
        viewModelScope.launch { characterRepository.toggleLock(id, locked) }
    }

    fun deleteCharacter(id: Long) {
        viewModelScope.launch { characterRepository.deleteCharacter(id) }
    }

    fun refreshTrends(platformFilter: String? = null) {
        viewModelScope.launch {
            _isBusy.value = true
            _trends.value = trendRepository.fetchTrends(settings.value, platformFilter)
            _isBusy.value = false
        }
    }

    fun generateStory() {
        val form = _storyForm.value
        val topic = form.topic.trim()
        if (topic.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            _generatedStory.value = storyRepository.generateStory(
                topic = topic,
                category = form.category,
                language = form.language,
                durationSec = form.durationSec,
                settings = settings.value
            )
            _isBusy.value = false
        }
    }

    fun saveCurrentStory(onSaved: () -> Unit) {
        val story = _generatedStory.value ?: return
        viewModelScope.launch {
            projectRepository.saveProjectWithStory(
                project = VideoProject(
                    title = story.title,
                    category = story.category,
                    language = story.language,
                    durationSec = story.durationSec,
                    sceneCount = story.scenes.size,
                    status = "Script Ready",
                    isSample = false
                ),
                story = story
            )
            onSaved()
        }
    }

    fun openProjectStory(project: VideoProject, onLoaded: () -> Unit) {
        viewModelScope.launch {
            val saved = projectRepository.getStoryForProject(project.id)
            if (saved != null) {
                _generatedStory.value = saved
                _storyForm.value = StoryFormState(
                    topic = saved.title,
                    category = saved.category,
                    language = saved.language,
                    durationSec = saved.durationSec
                )
            }
            onLoaded()
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch { projectRepository.deleteProject(projectId) }
    }

    fun updateSettings(newSettings: AppSettings) {
        viewModelScope.launch { settingsRepository.updateSettings(newSettings) }
    }
}

class MainViewModelFactory(
    private val projectRepository: ProjectRepository,
    private val trendRepository: TrendRepository,
    private val storyRepository: StoryRepository,
    private val characterRepository: CharacterRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(projectRepository, trendRepository, storyRepository, characterRepository, settingsRepository) as T
    }
}
