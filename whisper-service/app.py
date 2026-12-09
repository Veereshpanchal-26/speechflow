from fastapi import FastAPI, UploadFile, File, HTTPException
from faster_whisper import WhisperModel
import tempfile, os
app = FastAPI(title="SpeechFlow Whisper Service")
# CPU-friendly starter model. First launch downloads model weights.
model = WhisperModel(os.getenv("WHISPER_MODEL", "tiny"), device="cpu", compute_type="int8")
@app.get("/health")
def health(): return {"status":"ok","model":os.getenv("WHISPER_MODEL","tiny")}
@app.post("/transcribe")
async def transcribe(file: UploadFile = File(...)):
    suffix = os.path.splitext(file.filename or "audio.webm")[1] or ".webm"
    path = None
    try:
        with tempfile.NamedTemporaryFile(delete=False,suffix=suffix) as tmp:
            tmp.write(await file.read()); path=tmp.name
        segments, info = model.transcribe(path, beam_size=1, vad_filter=True)
        text = " ".join(segment.text.strip() for segment in segments).strip()
        return {"text":text,"language":info.language,"language_probability":info.language_probability}
    except Exception as exc:
        raise HTTPException(status_code=500,detail=str(exc))
    finally:
        if path and os.path.exists(path): os.remove(path)
