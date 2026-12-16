from fastapi import FastAPI

app = FastAPI(
    title="DevFlow AI Service",
    description="AI-powered code review service",
    version="1.0.0"
)


@app.get("/")
def root():
    return {
        "message": "Welcome to DevFlow AI Service"
    }


@app.get("/health")
def health_check():
    return {
        "status": "healthy",
        "service": "DevFlow AI Service"
    }
