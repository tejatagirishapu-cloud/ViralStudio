"""
Viral Studio — Automatic Video Assembler (FFmpeg)
Works on Linux cloud servers (FastAPI) OR directly inside Termux on Realme GT 7T.
Requires ffmpeg installed (`pkg install ffmpeg` in Termux or `apt install ffmpeg`).
"""
import subprocess
from pathlib import Path
from typing import List


def write_srt(scenes: List[dict], out_path: Path) -> Path:
    def fmt(sec: int) -> str:
        return f"{sec // 3600:02d}:{(sec % 3600) // 60:02d}:{sec % 60:02d},000"

    t = 0
    blocks = []
    for i, sc in enumerate(scenes, start=1):
        start = fmt(t)
        t += max(1, int(sc.get("duration_sec", 5)))
        end = fmt(t)
        text = sc.get("dialogue", "").strip()
        blocks.append(f"{i}\n{start} --> {end}\n{text}")
    out_path.write_text("\n\n".join(blocks), encoding="utf-8")
    return out_path


def render_vertical_mp4(
    scenes_txt: Path,
    voiceover_wav: Path,
    bgm_mp3: Path,
    srt_file: Path,
    output_mp4: Path,
    width: int = 1080,
    height: int = 1920,
    fps: int = 30,
    bgm_volume: float = 0.20,
    burn_subtitles: bool = True,
) -> Path:
    vf_parts = [
        f"scale={width}:{height}:force_original_content_ratio=increase",
        f"crop={width}:{height}",
        f"fps={fps}",
    ]
    if burn_subtitles:
        vf_parts.append(f"subtitles={srt_file}")

    cmd = [
        "ffmpeg", "-y",
        "-f", "concat", "-safe", "0", "-i", str(scenes_txt),
        "-i", str(voiceover_wav),
        "-i", str(bgm_mp3),
        "-vf", ",".join(vf_parts),
        "-filter_complex", f"[2:a]volume={bgm_volume:.2f}[bgm];[1:a][bgm]amix=inputs=2:duration=first[aout]",
        "-map", "0:v", "-map", "[aout]",
        "-c:v", "libx264", "-pix_fmt", "yuv420p", "-r", str(fps),
        "-c:a", "aac", "-shortest",
        str(output_mp4),
    ]
    subprocess.run(cmd, check=True)
    return output_mp4
