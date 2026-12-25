package com.viralstudio.app.domain.model

enum class VideoLanguage(val displayName: String, val code: String) {
    TELUGU("Telugu", "te"),
    ENGLISH("English", "en"),
    HINDI("Hindi", "hi")
}

enum class VideoCategory(val id: String, val fullName: String, val shortName: String) {
    CARTOON_3D("3d_cartoon", "3D Cartoon Animation", "3D Cartoon"),
    ANIME("anime", "Anime", "Anime"),
    COMEDY("comedy", "Comedy", "Comedy"),
    BROTHER_SISTER("brother_sister", "Brother and Sister Stories", "Brother & Sister"),
    EMOTIONAL("emotional", "Emotional Stories", "Emotional"),
    FRIENDSHIP("friendship", "Friendship Stories", "Friendship"),
    HORROR("horror", "Horror", "Horror"),
    FANTASY("fantasy", "Fantasy", "Fantasy"),
    ACTION("action", "Action", "Action"),
    MOTIVATIONAL("motivational", "Motivational Stories", "Motivational"),
    MORAL("moral", "Moral Stories", "Moral Stories"),
    EDUCATIONAL("educational", "Educational Videos", "Educational"),
    SCI_TECH("sci_tech", "Science and Technology Facts", "Sci & Tech Facts"),
    ENTERTAINMENT("entertainment", "Entertainment", "Entertainment"),
    MYTHOLOGY("mythology", "Mythological Fiction", "Mythology")
}

data class TrendIdea(
    val id: String,
    val platform: String,
    val category: VideoCategory,
    val title: String,
    val suggestedTitle: String = title,
    val description: String = "",
    val viralPotentialScore: Int,
    val recommendedDurationSec: Int,
    val reason: String,
    val hashtags: List<String>,
    val sourceLabel: String = "Sample Pattern"
)

data class StoryScene(
    val sceneNumber: Int,
    val durationSec: Int,
    val cameraAngle: String,
    val emotion: String,
    val dialogue: String,
    val visualDescription: String
)

data class GeneratedStory(
    val id: Long = 0,
    val projectId: Long? = null,
    val title: String,
    val category: VideoCategory,
    val language: VideoLanguage,
    val durationSec: Int,
    val hook: String,
    val fullStory: String,
    val scenes: List<StoryScene>,
    val endingCta: String,
    val sourceLabel: String
)

data class VideoProject(
    val id: Long = 0,
    val title: String,
    val category: VideoCategory,
    val language: VideoLanguage,
    val durationSec: Int,
    val sceneCount: Int,
    val status: String,
    val isSample: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class StudioModule(
    val name: String,
    val phaseLabel: String,
    val isWorkingNow: Boolean
)

data class AppSettings(
    val defaultLanguage: VideoLanguage = VideoLanguage.TELUGU,
    val exportResolution: String = "1080x1920",
    val exportFps: Int = 30,
    val localOnlyMode: Boolean = true,
    val backendBaseUrl: String = ""
)


data class CharacterProfile(
    val id: Long = 0,
    val name: String,
    val role: String,
    val artStyle: String,
    val faceTraits: String,
    val hairstyle: String,
    val clothing: String,
    val accessories: String = "",
    val referenceImagePath: String = "",
    val seedNumber: Long,
    val isLocked: Boolean = true,
    val isSample: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun buildLockedScenePrompt(pose: String, emotion: String, cameraAngle: String): String {
        val accPart = if (accessories.isNotBlank()) "Accessories: $accessories. " else ""
        return "[CHARACTER LOCK | SEED:$seedNumber] $name ($role), $artStyle. " +
            "Face: $faceTraits. Hair: $hairstyle. Outfit: $clothing. $accPart" +
            "Pose: $pose. Emotion: $emotion. Camera: $cameraAngle. " +
            "Preserve exact facial identity, hairstyle, and clothing from reference image. 9:16 vertical."
    }
}
