from pathlib import Path
from fastapi import FastAPI
from pydantic import BaseModel, Field
import joblib

app = FastAPI(title="BugFlow Severity Prediction API", version="1.0.0")
MODEL_PATH = Path(__file__).parent / "severity_pipeline.joblib"
pipeline = None
if MODEL_PATH.exists():
    try:
        pipeline = joblib.load(MODEL_PATH)
    except Exception:
        pipeline = None

class PredictionRequest(BaseModel):
    title: str = Field(min_length=1, max_length=180)
    description: str = Field(min_length=1, max_length=5000)

@app.get("/health")
def health():
    return {"status": "UP", "model_loaded": pipeline is not None}

@app.post("/predict")
def predict(payload: PredictionRequest):
    text = f"{payload.title} {payload.description}"
    if pipeline is not None:
        severity = str(pipeline.predict([text])[0]).upper()
        confidence = float(max(pipeline.predict_proba([text])[0])) if hasattr(pipeline, "predict_proba") else None
        return {"severity": severity, "confidence": round(confidence, 3) if confidence is not None else None, "model": "tfidf-logistic-regression"}
    lower = text.lower()
    if any(word in lower for word in ("crash", "data loss", "security", "payment", "cannot login", "unavailable")):
        severity = "CRITICAL"
    elif any(word in lower for word in ("error", "fail", "broken", "exception", "invalid")):
        severity = "HIGH"
    elif any(word in lower for word in ("slow", "delay", "performance")):
        severity = "MEDIUM"
    else:
        severity = "LOW"
    return {"severity": severity, "confidence": None, "model": "rule-based-fallback", "note": "Train the included pipeline to enable ML predictions."}
