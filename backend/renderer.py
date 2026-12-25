import asyncio
import json
import subprocess
import uuid
from pathlib import Path
from typing import List
import edge_tts

OUTPUT_ROOT = Path("renders")
OUTPUT_ROOT.mkdir(parents=True, exist_ok=True)

VOICE_MAP = {
    ("Telugu", "Female"): "te-IN-ShrutiNeural",
    ("Telugu", "Male"): "te-IN-MohanNeural",
    ("Hindi", "Female"): "hi-IN-SwaraNeural",
    ("Hindi", "Male"): "hi-IN-MadhurNeural",
    ("English", "Female"): "en-IN-NeerjaNeural",
    ("English", "Male"): "en-IN-PrabhatNeural",
}

def _fmt_srt_time(seconds: float) -> str:
    h = int(seconds // 3600)
    m = int((seconds % 3600) // 60)
    s = int(seconds % 60)
    ms = int((seconds - int(seconds)) * 1000)
    return f"{h:02d}:{m:02d}:{s:02d},{ms:03d}"

def _write_srt(scenes: List[dict], srt_path: Path):
    lines = []
    for idx, sc in enumerate(scenes, start=1):
        lines.append(str(idx))
        lines.append(f"{_fmt_srt_time(sc['start'])} --> {_fmt_srt_time(sc['end'])}")
        lines.append(sc["text"])
        lines.append("")
    srt_path.write_text("\n".join(lines), encoding="utf-8")

async def _synthesize_tts(text: str, voice: str, out_mp3: Path):
    comm = edge_tts.Communicate(text=text, voice=voice)
    await comm.save(str(out_mp3))

def _probe_duration(media_path: Path) -> float:
    cmd = [
        "ffprobe", "-v", "error",
        "-show_entries", "format=duration",
        "-of", "default=noprint_wrappers=1:nokey=1",
        str(media_path),
    ]
    res = subprocess.run(cmd, capture_output=True, text=True, check=True)
    return max(2.0, float(res.stdout.strip()))

async def render_script_to_mp4(
    script: str,
    language: str = "Telugu",
    voice_gender: str = "Female",
    resolution: str = "1080x1920",
    fps: int = 30,
    burn_subtitles: bool = True,
) -> dict:
    job_id = uuid.uuid4().hex[:12]
    job_dir = OUTPUT_ROOT / job_id
    job_dir.mkdir(parents=True, exist_ok=True)

    lines = [l.strip() for l in script.splitlines() if l.strip()]
    if not lines:
        raise ValueError("Script cannot be empty.")

    voice = VOICE_MAP.get((language, voice_gender), "en-IN-NeerjaNeural")
    full_audio = job_dir / "voiceover.mp3"
    await _synthesize_tts(" ".join(lines), voice, full_audio)

    total_duration = _probe_duration(full_audio)
    total_words = sum(max(1, len(l.split())) for l in lines)
    scenes = []
    cursor = 0.0
    for line in lines:
        share = max(1, len(line.split())) / total_words
        dur = max(1.5, total_duration * share)
        scenes.append({"text": line, "start": cursor, "end": cursor + dur, "dur": round(dur, 2)})
        cursor += dur
    scenes[-1]["end"] = total_duration

    srt_path = job_dir / "subtitles.srt"
    _write_srt(scenes, srt_path)

    w, h = (1080, 1920) if resolution == "1080x1920" else (720, 1280)
    out_mp4 = job_dir / "viral_studio_final.mp4"

    # Build clean high-quality 9:16 vertical gradient video synced to real edge-tts voiceover & SRT subtitles
    # (Replace the lavfi background input with AI-generated scene clips/images when connected to a video model.)
    vf_filters = [f"scale={w}:{h}", f"fps={fps}"]
    if burn_subtitles:
        escaped_srt = str(srt_path.resolve()).replace("\\", "/").replace(":", "\\:")
        vf_filters.append(f"subtitles='{escaped_srt}':force_style='FontSize=20,PrimaryColour=&HFFFFFF&,OutlineColour=&H000000&,BorderStyle=1,Outline=2,Alignment=2,MarginV=120'")

    cmd = [
        "ffmpeg", "-y",
        "-f", "lavfi",
        "-i", f"color=c=#0D1026:s={w}x{h}:d={total_duration:.2f}:r={fps}",
        "-i", str(full_audio),
        "-vf", ",".join(vf_filters),
        "-c:v", "libx264",
        "-preset", "medium",
        "-crf", "18",
        "-pix_fmt", "yuv420p",
        "-c:a", "aac",
        "-b:a", "192k",
        "-shortest",
        str(out_mp4),
    ]
    subprocess.run(cmd, check=True)

    meta = {
        "job_id": job_id,
        "status": "READY",
        "language": language,
        "voice": voice,
        "resolution": f"{w}x{h}",
        "fps": fps,
        "duration_sec": round(total_duration, 2),
        "video_path": str(out_mp4),
        "srt_path": str(srt_path),
        "download_url": f"/api/v1/pipeline/download/{job_id}",
        "scenes": scenes,
    }
    (job_dir / "meta.json").write_text(json.dumps(meta, indent=2), encoding="utf-8")
    return meta
