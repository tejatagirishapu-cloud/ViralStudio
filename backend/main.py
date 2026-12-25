import json
import os
from typing import List, Optional
import httpx
from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="Viral Studio API", version="0.2.0-phase1")

GEMINI_API_KEY = os.getenv("GEMINI_API_KEY", "").strip()
YOUTUBE_API_KEY = os.getenv("YOUTUBE_API_KEY", "").strip()

class StoryRequest(BaseModel):
    topic: str
    category_id: str = "3d_cartoon"
    category_name: str = "3D Cartoon Animation"
    language: str = "Telugu"
    duration_sec: int = 45

class SceneItem(BaseModel):
    scene_number: int
    duration_sec: int
    camera_angle: str
    emotion: str
    dialogue: str
    visual_description: str

@app.get("/health")
def health():
    return {
        "status": "ok",
        "service": "Viral Studio API",
        "gemini_configured": bool(GEMINI_API_KEY),
        "youtube_configured": bool(YOUTUBE_API_KEY),
    }

@app.get("/api/v1/trends")
async def get_trends(platform: Optional[str] = None):
    if YOUTUBE_API_KEY:
        try:
            url = (
                "https://www.googleapis.com/youtube/v3/videos"
                f"?part=snippet&chart=mostPopular&regionCode=IN&maxResults=8&key={YOUTUBE_API_KEY}"
            )
            async with httpx.AsyncClient(timeout=12) as client:
                r = await client.get(url)
                r.raise_for_status()
                items = r.json().get("items", [])
            trends = []
            for idx, item in enumerate(items):
                sn = item.get("snippet", {})
                title = sn.get("title", "Trending Topic")
                trends.append({
                    "id": item.get("id", f"yt_{idx}"),
                    "platform": "YouTube Shorts",
                    "category_id": "entertainment",
                    "title": f"Original spin on: {title[:60]}",
                    "suggested_title": f"{title[:50]} — Animated Take",
                    "description": "Inspired by publicly trending Indian topics; rewrite completely originally.",
                    "viral_potential_score": 82,
                    "recommended_duration_sec": 45,
                    "reason": "Currently popular in YouTube Data API v3 India public charts.",
                    "hashtags": ["#ShortsIndia", "#ViralStudio", "#OriginalStory"],
                    "source": "YouTube Data API v3",
                })
            return {"trends": trends}
        except Exception:
            pass

    fallback = [
        {
            "id": "t1",
            "platform": "YouTube Shorts",
            "category_id": "brother_sister",
            "title": "Little Sister's Secret Birthday Gift",
            "suggested_title": "She Saved Every Coin For 100 Days...",
            "description": "Heartwarming sibling story with emotional twist ending.",
            "viral_potential_score": 88,
            "recommended_duration_sec": 45,
            "reason": "Emotional opening hook and relatable family bond encourage rewatches.",
            "hashtags": ["#SiblingStory", "#TeluguShorts", "#3DAnimation"],
            "source": "Sample Pattern",
        },
        {
            "id": "t2",
            "platform": "Instagram Reels",
            "category_id": "sci_tech",
            "title": "What If Earth Stopped Spinning for 5 Seconds?",
            "suggested_title": "5 Seconds Without Rotation? Watch This!",
            "description": "Fast-paced animated physics explainer.",
            "viral_potential_score": 91,
            "recommended_duration_sec": 35,
            "reason": "High-curiosity opening question boosts completion rate.",
            "hashtags": ["#SciTechFacts", "#WhatIf", "#HindiFacts"],
            "source": "Sample Pattern",
        },
    ]
    if platform and platform != "All":
        fallback = [t for t in fallback if t["platform"] == platform]
    return {"trends": fallback}

@app.post("/api/v1/story/generate")
async def generate_story(req: StoryRequest):
    if GEMINI_API_KEY:
        prompt = (
            f"Create an original vertical short video script in {req.language} for category "
            f"{req.category_name}, duration {req.duration_sec}s, topic: '{req.topic}'. "
            "Return ONLY valid JSON with keys: title, hook, full_story, ending_cta, and scenes "
            "(array of objects with scene_number, duration_sec, camera_angle, emotion, dialogue, visual_description)."
        )
        try:
            url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key={GEMINI_API_KEY}"
            payload = {"contents": [{"parts": [{"text": prompt}]}]}
            async with httpx.AsyncClient(timeout=25) as client:
                r = await client.post(url, json=payload)
                r.raise_for_status()
                raw = r.json()["candidates"][0]["content"]["parts"][0]["text"]
                raw = raw.strip().removeprefix("```json").removeprefix("```").removesuffix("```").strip()
                data = json.loads(raw)
                data["source"] = "Gemini Free Tier API"
                return data
        except Exception:
            pass

    count = 4 if req.duration_sec <= 35 else 5
    per = max(5, req.duration_sec // count)
    return {
        "title": req.topic,
        "hook": f"{req.topic} — wait for the twist at the end!",
        "full_story": f"An original {req.category_name} short crafted in {req.language} around '{req.topic}'.",
        "scenes": [
            {
                "scene_number": i + 1,
                "duration_sec": per,
                "camera_angle": ["Extreme Close-Up", "Medium Shot", "Low Angle Pan", "Wide Reveal", "Hero Close-Up"][i],
                "emotion": ["Intrigued", "Hopeful", "Determined", "Emotional", "Warm Smile"][i],
                "dialogue": f"Scene {i+1} dialogue in {req.language} for {req.topic}.",
                "visual_description": f"9:16 vertical {req.category_name} frame showing beat {i+1}.",
            }
            for i in range(count)
        ],
        "ending_cta": "Like, share with a friend, and follow for more stories!",
        "source": "FastAPI Fallback Template",
    }


class CharacterLockRequest(BaseModel):
    name: str
    role: str = "Lead Character"
    art_style: str = "3D Cartoon Animation"
    face_traits: str
    hairstyle: str
    clothing: str
    accessories: str = ""
    seed_number: int
    pose: str = "Standing"
    emotion: str = "Warm Smile"
    camera_angle: str = "Medium Shot"

@app.post("/api/v1/characters/lock-prompt")
def build_character_lock_prompt(req: CharacterLockRequest):
    acc = f"Accessories: {req.accessories}. " if req.accessories else ""
    prompt = (
        f"[CHARACTER LOCK | SEED:{req.seed_number}] {req.name} ({req.role}), {req.art_style}. "
        f"Face: {req.face_traits}. Hair: {req.hairstyle}. Outfit: {req.clothing}. {acc}"
        f"Pose: {req.pose}. Emotion: {req.emotion}. Camera: {req.camera_angle}. "
        "Preserve exact facial identity, hairstyle, and clothing from reference image. 9:16 vertical."
    )
    return {"prompt": prompt, "seed_number": req.seed_number, "locked": True}


class MediaPlanRequest(BaseModel):
    scene_number: int
    prompt: str
    art_style: str = "3D Cartoon Animation"
    camera_motion: str = "Zoom In"
    aspect_ratio: str = "9:16"

@app.post("/api/v1/media/image-plan")
def create_image_plan(req: MediaPlanRequest):
    return {
        "scene_number": req.scene_number,
        "status": "PROMPT_READY_MODEL_PENDING",
        "is_real_video": False,
        "aspect_ratio": req.aspect_ratio,
        "camera_motion": req.camera_motion,
        "note": "Attach a free-tier Hugging Face / Flux / Wan video endpoint in backend env vars to render actual media."
    }

class AudioPlanRequest(BaseModel):
    language: str = "Telugu"
    voice_gender: str = "Female"
    text: str
    bgm_mood: str = "Emotional Piano"
    sfx_cue: str = "Sparkle"

@app.post("/api/v1/media/audio-plan")
def create_audio_plan(req: AudioPlanRequest):
    return {
        "language": req.language,
        "voice_gender": req.voice_gender,
        "bgm_mood": req.bgm_mood,
        "sfx_cue": req.sfx_cue,
        "status": "READY_FOR_TTS_SYNC",
        "text_length": len(req.text)
    }


class AutoVideoRequest(BaseModel):
    script_text: str

@app.post("/api/v1/pipeline/auto-video")
def auto_video_plan(req: AutoVideoRequest):
    import re
    text = req.script_text.strip()
    if any("\u0c00" <= ch <= "\u0c7f" for ch in text):
        lang = "Telugu"
    elif any("\u0900" <= ch <= "\u097f" for ch in text):
        lang = "Hindi"
    else:
        lang = "English"

    lines = [l.strip() for l in text.splitlines() if l.strip()]
    cursor = 0
    scenes = []
    srt_blocks = []

    for idx, line in enumerate(lines):
        m = re.search(r"(\d+)\s*s", line, re.IGNORECASE)
        dur = max(3, int(m.group(1))) if m else 8
        dialogue = line.split(":", 1)[1].strip() if ":" in line else line
        low = line.lower()
        gender = "Female" if any(k in low for k in ["ananya", "sister", "she", "అక్క", "చెల్లి", "बहन"]) else (
            "Male" if any(k in low for k in ["rohan", "brother", "he", "అన్న", "నాన్న", "भाई"]) else "Narrator"
        )
        start, end = cursor, cursor + dur
        cursor = end
        scenes.append({
            "scene_number": idx + 1,
            "start_sec": start,
            "end_sec": end,
            "duration_sec": dur,
            "voice_gender": gender,
            "dialogue": dialogue,
        })
        srt_blocks.append(f"{idx+1}\n00:{start//60:02d}:{start%60:02d},000 --> 00:{end//60:02d}:{end%60:02d},000\n{dialogue}")

    inputs = " ".join(f"-loop 1 -t {s['duration_sec']} -i scene_{s['scene_number']}.png" for s in scenes)
    ffmpeg_cmd = (
        f'ffmpeg {inputs} -i voiceover_mix.wav -i bgm_soft.mp3 '
        f'-filter_complex "scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,fps=30,subtitles=captions.srt" '
        f'-c:v libx264 -pix_fmt yuv420p -c:a aac -shortest viral_studio_output.mp4'
    )
    return {
        "detected_language": lang,
        "scene_count": len(scenes),
        "total_duration_sec": cursor,
        "scenes": scenes,
        "srt": "\n\n".join(srt_blocks),
        "ffmpeg_command": ffmpeg_cmd,
    }


from fastapi.responses import FileResponse
from renderer import OUTPUT_ROOT, render_script_to_mp4

class PipelineRenderRequest(BaseModel):
    script: str
    language: str = "Telugu"
    voice_gender: str = "Female"
    resolution: str = "1080x1920"
    fps: int = 30
    burn_subtitles: bool = True

@app.post("/api/v1/pipeline/render")
async def pipeline_render(req: PipelineRenderRequest):
    return await render_script_to_mp4(
        script=req.script,
        language=req.language,
        voice_gender=req.voice_gender,
        resolution=req.resolution,
        fps=req.fps,
        burn_subtitles=req.burn_subtitles,
    )

@app.get("/api/v1/pipeline/download/{job_id}")
def pipeline_download(job_id: str):
    mp4_path = OUTPUT_ROOT / job_id / "viral_studio_final.mp4"
    if not mp4_path.exists():
        return {"error": "Render job not found"}
    return FileResponse(
        path=str(mp4_path),
        media_type="video/mp4",
        filename=f"ViralStudio_{job_id}_1080x1920.mp4",
    )
