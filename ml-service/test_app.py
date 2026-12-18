from fastapi.testclient import TestClient
from app import app
client = TestClient(app)

def test_health():
    assert client.get("/health").status_code == 200

def test_prediction():
    response = client.post("/predict", json={"title":"Application crashes","description":"Users lose data"})
    assert response.status_code == 200
    assert response.json()["severity"] in {"CRITICAL","HIGH","MEDIUM","LOW"}
