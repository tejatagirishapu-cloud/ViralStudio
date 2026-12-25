"""
Viral Studio — FFmpeg Automatic Vertical Video Engine (1080x1920, 30 FPS, MP4)
Combines scene clips or Ken Burns animated images, burns in SRT subtitles,
and mixes voiceover + optional BGM into a Shorts/Reels-ready MP4.
"""
import subprocess
from pathlib import Path
from typing import List, Optional

def build_srt(lines: List[str], durations: List[float], out_path: Path) -> Path:
    def fmt(sec: float) -> str:
        ms = int(round((sec - int(sec)) * 1000))
        s = int(sec)
        h, s = divmod(s, 3600)
        m, s = divmod(s, 60)
        return f"{h:02d}:{m:02d}:{s:02d},{ms:03d}"

    t = 0.0
    blocks = []
    for idx, (text, dur) in enumerate(zip(lines, durations), start=1):
        blocks.append(f"{idx}\n{fmt(t)} --> {fmt(t + dur)}\n{text}\n")
        t += dur
    out_path.write_text("\n".join(blocks), encoding="utf-8")
    return out_path

def render_vertical_mp4(
    scene_paths: List[Path],
    output_mp4: Path,
    voiceover_path: Optional[Path] = None,
    bgm_path: Optional[Path] = None,
    srt_path: Optional[Path] = None,
    width: int = 1080,
    height: int = 1920,
    fps: int = 30
) -> Path:
    concat_file = output_mp4.with_suffix(".txt")
    concat_file.write_text(
        "\n".join(f"file '{p.resolve()}'" for p in scene_paths),
        encoding="utf-8"
    )
    vf = f"scale={width}:{height}:force_original_aspect_ratio=increase,crop={width}:{height},fps={fps}"
    if srt_path and srt_path.exists():
        vf += f",subtitles='{srt_path.resolve()}'"

    cmd = ["ffmpeg", "-y", "-f", "concat", "-safe", "0", "-i", str(concat_file)]
    if voiceover_path and voiceover_path.exists():
        cmd += ["-i", str(voiceover_path)]
    if bgm_path and bgm_path.exists():
        cmd += ["-i", str(bgm_path)]
    cmd += ["-vf", vf, "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-shortest", str(output_mp4)]
    subprocess.run(cmd, check=True)
    concat_file.unlink(missing_ok=True)
    return output_mp4
