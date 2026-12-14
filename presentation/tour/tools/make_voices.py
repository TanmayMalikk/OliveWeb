"""Render the tour's narrator and caller lines with Kokoro-82M (offline, on this PC).

Usage (from a venv with `pip install kokoro-onnx soundfile`):
  python make_voices.py <lines.txt> <model-dir> [--only-missing]

lines.txt: one line per spoken line, "n|text" (narrator) or "e|text" (Elise, the caller).
Collect it from the tour itself: window.__tour.said after a full ?fast run (see README).
<model-dir> holds kokoro-v1.0.onnx and voices-v1.0.bin (github.com/thewh1teagle/kokoro-onnx releases).

Writes ../audio/<id>.ogg and ../audio/manifest.json ({ exact line text: file }). The page looks
lines up by their exact text, so any wording change needs a re-run (with --only-missing it's quick).
"""
import hashlib, json, re, sys
from pathlib import Path

import numpy as np
import soundfile as sf
from kokoro_onnx import Kokoro

VOICES = {
    # Narrator: warm, calm, unhurried but not slow.
    "n": dict(voice="af_heart", speed=1.04),
    # Elise on the phone: a different, brighter friend's voice.
    "e": dict(voice="af_bella", speed=1.0),
}
# Spoken forms for things a TTS engine tends to misread. The manifest key stays the on-screen text.
SAY = [
    # Respelled as plain words: dots and hyphens make the engine pause between letters ("A--I").
    (r"#(\d+)", r"number \1"),
    (r"\bWear OS\b", "Wear oh ess"),
    (r"\bPDF\b", "pee dee eff"),
    (r"\bGPS\b", "jee pee ess"),
    (r"\bElise(['’]s)?\b", r"Eleese\1"),
    (r"\bPINs\b", "pins"),
    (r"\bPIN\b", "pin"),
    (r"\bOPAQUE\b", "opaque"),
    (r"\blives\b", "livz"),
    (r"\bread right on the phone\b", "red right on the phone"),
    (r"^\.\.\.", ""),
    (r"\.\.\.$", "…"),
]


def spoken(text: str) -> str:
    for pat, rep in SAY:
        text = re.sub(pat, rep, text)
    return text.replace("’", "'")


# Pauses (seconds) after each kind of punctuation, so the narrator breathes like a person reading aloud.
PAUSE = {",": 0.11, ";": 0.32, ":": 0.32, "—": 0.30, "–": 0.30, ".": 0.46, "!": 0.46, "?": 0.50, "…": 0.40}


def segments(text: str):
    """Split spoken text after punctuation, giving (chunk, pause_after) pairs."""
    parts = re.split(r"(?<=[,;:.!?…—–])\s+", text.strip())
    out, buf = [], ""
    for part in parts:
        buf = f"{buf} {part}".strip()
        if len(buf) < 6 and part is not parts[-1]:  # too short to voice on its own
            continue
        out.append((buf, PAUSE.get(buf[-1], 0.0)))
        buf = ""
    if buf:
        out.append((buf, 0.0))
    return out


def trim_and_ramp(samples, rate, thresh=0.004, keep_ms=12, ramp_ms=8):
    """Trim leading/trailing silence down to keep_ms and softly ramp edges so joins stay click-free."""
    idx = np.flatnonzero(np.abs(samples) > thresh)
    if not idx.size:
        return samples
    keep = int(rate * keep_ms / 1000)
    start = max(0, int(idx[0]) - keep)
    end = min(len(samples), int(idx[-1]) + 1 + keep)
    out = np.array(samples[start:end], copy=True)
    ramp = min(int(rate * ramp_ms / 1000), len(out) // 4)
    if ramp > 1:
        env = np.linspace(0.0, 1.0, ramp, dtype=out.dtype)
        out[:ramp] *= env
        out[-ramp:] *= env[::-1]
    return out


def synth(kokoro, text, cfg):
    chunks, rate = [], 24000
    for seg, pause in segments(text):
        samples, rate = kokoro.create(seg, voice=cfg["voice"], speed=cfg["speed"], lang="en-us")
        chunks.append(trim_and_ramp(samples, rate))
        if pause:
            chunks.append(np.zeros(int(rate * pause), dtype=samples.dtype))
    if chunks and len(chunks) > 1 and chunks[-1].max() == 0:
        chunks.pop()
    return np.concatenate(chunks), rate


def main() -> None:
    lines_path, model_dir = Path(sys.argv[1]), Path(sys.argv[2])
    only_missing = "--only-missing" in sys.argv
    out = Path(__file__).resolve().parent.parent / "audio"
    out.mkdir(exist_ok=True)
    man_path = out / "manifest.json"
    manifest = json.loads(man_path.read_text("utf-8")) if man_path.exists() else {}
    kokoro = Kokoro(str(model_dir / "kokoro-v1.0.onnx"), str(model_dir / "voices-v1.0.bin"))
    wanted = {}
    for raw in lines_path.read_text("utf-8").splitlines():
        if "|" not in raw:
            continue
        who, text = raw.split("|", 1)
        cfg = VOICES[who.strip()]
        said_as = spoken(text)
        key = f"p3|{who}|{cfg['voice']}|{cfg['speed']}|{text}" + ("" if said_as == text.replace("’", "'") else f"|{said_as}")
        fid = hashlib.sha1(key.encode()).hexdigest()[:12] + ".ogg"
        wanted[text] = fid
        if only_missing and (out / fid).exists():
            continue
        samples, rate = synth(kokoro, said_as, cfg)
        pad = np.zeros(int(rate * 0.025), dtype=samples.dtype)  # a subtle breath either side
        sf.write(out / fid, np.concatenate([pad, samples, pad]), rate, format="OGG", subtype="VORBIS")
        print(f"{who} {len(samples) / rate:5.1f}s  {text[:70]}")
    for f in out.glob("*.ogg"):  # drop clips no line uses any more
        if f.name not in wanted.values():
            f.unlink()
    man_path.write_text(json.dumps(wanted, ensure_ascii=False, indent=1), "utf-8")
    print(f"{len(wanted)} lines -> {out}")


if __name__ == "__main__":
    main()
