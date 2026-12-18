"""Train a small TF-IDF + Logistic Regression pipeline from the bundled starter examples."""
from pathlib import Path
import joblib
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.pipeline import Pipeline

samples = [
 ("Application crashes and causes data loss", "CRITICAL"),
 ("Payment endpoint unavailable for all customers", "CRITICAL"),
 ("Security token bypass allows unauthorized access", "CRITICAL"),
 ("Login form accepts invalid email", "HIGH"),
 ("Null pointer exception while saving issue", "HIGH"),
 ("API request fails with server error", "HIGH"),
 ("Dashboard takes too long to load", "MEDIUM"),
 ("Search results are delayed", "MEDIUM"),
 ("Minor spacing issue on settings page", "LOW"),
 ("Tooltip text is incorrect", "LOW"),
 ("Button label should be updated", "LOW"),
 ("Documentation typo in help page", "LOW"),
] * 5
x, y = zip(*samples)
model = Pipeline([("tfidf", TfidfVectorizer(ngram_range=(1, 2))), ("classifier", LogisticRegression(max_iter=1000))])
model.fit(x, y)
joblib.dump(model, Path(__file__).parent / "severity_pipeline.joblib")
print("Saved severity_pipeline.joblib")
