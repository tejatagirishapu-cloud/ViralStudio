package com.viralstudio.app.data.local

import com.viralstudio.app.domain.model.GeneratedStory
import com.viralstudio.app.domain.model.StoryScene
import com.viralstudio.app.domain.model.VideoCategory
import com.viralstudio.app.domain.model.VideoLanguage

object LocalStoryGenerator {
    fun generate(
        topic: String,
        category: VideoCategory,
        language: VideoLanguage,
        durationSec: Int
    ): GeneratedStory {
        val count = when {
            durationSec <= 35 -> 4
            durationSec <= 60 -> 5
            else -> 6
        }
        val perScene = (durationSec / count).coerceAtLeast(5)
        val cleanTopic = topic.trim().ifEmpty { "An Unexpected Journey" }

        return when (language) {
            VideoLanguage.TELUGU -> GeneratedStory(
                title = cleanTopic,
                category = category,
                language = language,
                durationSec = durationSec,
                hook = "\"$cleanTopic\" — ఈ కథలో మొదటి 3 సెకన్లు మిమ్మల్ని ఆశ్చర్యపరుస్తాయి!",
                fullStory = "$cleanTopic అనే అంశంతో ఒక ఒరిజినల్ ${category.shortName} కథ. ఒక చిన్న నిర్ణయం పెద్ద మార్పును ఎలా తీసుకొచ్చిందో చూడండి.",
                scenes = buildList {
                    add(StoryScene(1, perScene, "Extreme Close-Up", "Curious / Surprised", "\"ఇది నిజంగానే జరిగిందా?!\"", "9:16 vertical opening shot introducing $cleanTopic with purple-cyan lighting."))
                    add(StoryScene(2, perScene, "Medium Shot", "Excited", "\"ఒక చిన్న ఆలోచనతో అంతా మొదలైంది...\"", "Lead character reacts warmly inside a stylized ${category.shortName} setting."))
                    add(StoryScene(3, perScene, "Low Angle Pan", "Determined", "\"ఎలాగైనా దీన్ని సాధించాలి!\"", "Rising tension beat with expressive facial emotion and smooth camera push-in."))
                    add(StoryScene(4, perScene, "Wide Cinematic Shot", "Joyful / Emotional", "\"చివరికి మన నమ్మకమే గెలిచింది.\"", "Payoff moment framed cleanly for vertical viewing."))
                    if (count >= 5) add(StoryScene(5, perScene, "Hero Close-Up", "Warm Smile", "\"మరిన్ని కథల కోసం ఫాలో అవ్వండి!\"", "Clean closing pose leaving safe space for captions."))
                    if (count >= 6) add(StoryScene(6, perScene, "Pull-Back Reveal", "Inspiring", "\"తర్వాతి కథలో కలుద్దాం!\"", "Slow zoom-out ending shot."))
                },
                endingCta = "ఈ కథ నచ్చితే లైక్ చేయండి, మీ ఫ్రెండ్స్‌తో షేర్ చేసి సబ్‌స్క్రైబ్ చేయండి!",
                sourceLabel = "Local Template (Phase 1)"
            )

            VideoLanguage.HINDI -> GeneratedStory(
                title = cleanTopic,
                category = category,
                language = language,
                durationSec = durationSec,
                hook = "\"$cleanTopic\" — पहले 3 सेकंड आपको अंत तक रुकने पर मजबूर कर देंगे!",
                fullStory = "$cleanTopic पर आधारित एक ओरिजिनल ${category.shortName} कहानी, जहाँ एक छोटे फैसले ने सब कुछ बदल दिया।",
                scenes = buildList {
                    add(StoryScene(1, perScene, "Extreme Close-Up", "Surprised", "\"क्या ऐसा सच में हो सकता है?!\"", "Dramatic 9:16 vertical opening shot introducing $cleanTopic."))
                    add(StoryScene(2, perScene, "Medium Shot", "Curious", "\"एक छोटी सी शुरुआत ने बड़ा मोड़ ले लिया...\"", "Stylized ${category.shortName} environment with expressive character."))
                    add(StoryScene(3, perScene, "Dynamic Tracking", "Determined", "\"अब पीछे हटने का समय नहीं है!\"", "Rising action shot with energetic camera movement."))
                    add(StoryScene(4, perScene, "Wide Cinematic Shot", "Emotional / Happy", "\"आखिरकार सच्चाई की जीत हुई।\"", "Heartwarming climax frame optimized for Shorts/Reels."))
                    if (count >= 5) add(StoryScene(5, perScene, "Hero Close-Up", "Warm Smile", "\"ऐसी और कहानियों के लिए फॉलो करें!\"", "Clean end-card frame with caption safe zone."))
                    if (count >= 6) add(StoryScene(6, perScene, "Pull-Back Reveal", "Hopeful", "\"मिलते हैं अगली कहानी में!\"", "Ambient pull-back ending."))
                },
                endingCta = "अगर कहानी पसंद आई तो लाइक करें, शेयर करें और सब्सक्राइब करें!",
                sourceLabel = "Local Template (Phase 1)"
            )

            VideoLanguage.ENGLISH -> GeneratedStory(
                title = cleanTopic,
                category = category,
                language = language,
                durationSec = durationSec,
                hook = "\"$cleanTopic\" — wait until you see what happens in the last 5 seconds.",
                fullStory = "An original ${category.shortName} short built around $cleanTopic with a gripping hook, expressive character beats, and a satisfying ending.",
                scenes = buildList {
                    add(StoryScene(1, perScene, "Extreme Close-Up", "Intrigued", "\"Nobody expected what happened next...\"", "High-contrast 9:16 vertical opening showcasing $cleanTopic."))
                    add(StoryScene(2, perScene, "Medium Shot", "Hopeful", "\"It started with one tiny decision.\"", "Consistent lead character enters a stylized ${category.shortName} world."))
                    add(StoryScene(3, perScene, "Low Angle Push-In", "Tense / Focused", "\"One chance. No turning back.\"", "Rising tension beat with dramatic purple-blue rim lighting."))
                    add(StoryScene(4, perScene, "Wide Reveal", "Joyful / Moved", "\"And that changed everything.\"", "Cinematic payoff shot framed for vertical video."))
                    if (count >= 5) add(StoryScene(5, perScene, "Hero Close-Up", "Smiling", "\"Want Part 2? Drop a comment!\"", "Clean closing pose with safe zone for subtitles."))
                    if (count >= 6) add(StoryScene(6, perScene, "Slow Zoom Out", "Inspiring", "\"See you in the next story!\"", "Soft glowing fade-out frame."))
                },
                endingCta = "Like this story? Share it with a friend and follow for Part 2!",
                sourceLabel = "Local Template (Phase 1)"
            )
        }
    }
}
