# SpeechFlow – Multilingual Speech-to-Text

A starter full-stack assignment implementation:
- Java 17 + Spring Boot REST API
- MySQL persistence using Spring Data JPA
- Python FastAPI + Faster-Whisper open-source speech recognition
- HTML/CSS/JavaScript dashboard with microphone recording and CRUD history

## Requirements
- Java 17+
- Maven
- MySQL 8+
- Python 3.10+
- FFmpeg may be required by the audio decoder depending on the audio format/environment.

## 1. Create database
```sql
CREATE DATABASE speechflow;
```
Default local DB settings are `root` with an empty password. Override with environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## 2. Start Whisper service
```bash
cd whisper-service
python -m venv venv
# Windows: venv\Scripts\activate
# macOS/Linux: source venv/bin/activate
pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 8001
```
The first start downloads the Faster-Whisper `tiny` model. This can take time and requires internet. Change `WHISPER_MODEL` to `base` for a larger model if resources permit.

## 3. Start Spring Boot
From the project root:
```bash
mvn spring-boot:run
```
Open http://localhost:8080

## API
- `GET /api/transcriptions` – list history
- `POST /api/transcriptions` – save manually supplied JSON `{ "text": "...", "language": "English" }`
- `POST /api/transcriptions/transcribe` – multipart form field `file` for audio; transcribes with Whisper and saves
- `PUT /api/transcriptions/{id}` – update JSON `{ "text": "edited text" }`
- `DELETE /api/transcriptions/{id}` – delete record

## Important notes
The dashboard records audio in the browser using MediaRecorder and sends it to the self-hosted Whisper service through Spring Boot. This is near-real-time chunk-after-stop transcription, not continuous streaming partial captions. Mixed-language performance depends on the model and audio clarity. Test Hindi/English code-switching with real speakers before claiming accuracy.

## Deployment
Deploy the Whisper service and Spring Boot API as separate services. Set `WHISPER_URL` in Spring Boot to the public Whisper service `/transcribe` endpoint. Configure a managed MySQL database and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The Spring Boot service serves the frontend from its own static resources. Free hosting plans may sleep and model download/startup may exceed their limits; verify a live deployment before sharing its URL.
## Backend Architecture

The backend is developed using Java Spring Boot.

### Backend Components

- SpeechFlowApplication: Main application entry point.
- TranscriptionController: Handles REST API requests.
- Transcription: Entity for storing transcription details.
- TranscriptionRepository: Database operations.
- WhisperClient: Communicates with the AI transcription service.

### REST API

- GET: Retrieve transcription history.
- POST: Create a transcription.
- PUT: Update an existing transcription.
- DELETE: Delete a transcription.