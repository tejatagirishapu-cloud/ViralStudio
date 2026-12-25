package com.viralstudio.app.data.local

import com.viralstudio.app.domain.model.StudioModule
import com.viralstudio.app.domain.model.TrendIdea
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage
import com.viralstudio.app.domain.model.VideoProject

object SampleData {
    val studioModules = listOf(
        StudioModule("Story Generator", "Phase 1", false),
        StudioModule("Character Studio", "Phase 2", false),
        StudioModule("Voice Studio", "Phase 3", false),
        StudioModule("Auto Video Editor", "Phase 4", false)
    )

    val pipelineSteps = listOf(
        "Trend Discovery",
        "Story & Hook Script",
        "Character Consistency",
        "Scene Breakdown",
        "9:16 Image Generation",
        "AI Video Animation",
        "Voiceover (TE / EN / HI)",
        "Music & SFX Mix",
        "Auto Edit & Subtitles",
        "1080x1920 MP4 Export"
    )

    val prototypeTrends = listOf(
        TrendIdea(
            id = "t1",
            platform = "YouTube Shorts",
            category = VideoCategory.BROTHER_SISTER,
            title = "Little Sister's Secret Birthday Gift",
            viralPotentialScore = 88,
            recommendedDurationSec = 45,
            reason = "Emotional opening hook with relatable sibling bond encourages rewatches and comments.",
            hashtags = listOf("#SiblingStory", "#TeluguShorts", "#3DAnimation")
        ),
        TrendIdea(
            id = "t2",
            platform = "Instagram Reels",
            category = VideoCategory.SCI_TECH,
            title = "What If Earth Stopped Spinning for 5 Seconds?",
            viralPotentialScore = 91,
            recommendedDurationSec = 35,
            reason = "High-curiosity question in the first 2 seconds keeps average watch duration high.",
            hashtags = listOf("#SciTechFacts", "#WhatIf", "#HindiFacts")
        ),
        TrendIdea(
            id = "t3",
            platform = "YouTube Shorts",
            category = VideoCategory.MYTHOLOGY,
            title = "Forgotten Boon of the Ancient Archer",
            viralPotentialScore = 84,
            recommendedDurationSec = 60,
            reason = "Cinematic anime-style visuals with dramatic narration resonate with regional audiences.",
            hashtags = listOf("#MythologyFiction", "#AnimeIndia", "#ViralStudio")
        ),
        TrendIdea(
            id = "t4",
            platform = "Instagram Reels",
            category = VideoCategory.MOTIVATIONAL,
            title = "The Chai Seller Who Kept One Notebook",
            viralPotentialScore = 86,
            recommendedDurationSec = 50,
            reason = "Underdog story arc with a strong payoff encourages shares and saves.",
            hashtags = listOf("#Motivation", "#MoralStory", "#ShortsIndia")
        )
    )

    val initialSampleProjects = listOf(
        VideoProject(
            title = "Sibling Promise in the Rain",
            category = VideoCategory.BROTHER_SISTER,
            language = VideoLanguage.TELUGU,
            durationSec = 60,
            sceneCount = 6,
            status = "Draft",
            isSample = true
        ),
        VideoProject(
            title = "Time Travel Coffee Shop",
            category = VideoCategory.SCI_TECH,
            language = VideoLanguage.ENGLISH,
            durationSec = 45,
            sceneCount = 5,
            status = "Prototype",
            isSample = true
        )
    )
}
