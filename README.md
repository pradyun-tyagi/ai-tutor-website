# AI Tutor

A starter monorepo for an AI-assisted learning tutor using:

- Backend: Java Spring Boot
- Frontend: Next.js
- AI: Gemini-style generative responses via HTTP

## Folder structure

- `backend/` Spring Boot backend
- `frontend/` Next.js frontend

## Setup

### Backend

1. Open `d:\pradyun\Kgp\projects\ai-tutor\backend`
2. Run `mvn clean package`
3. Run `mvn spring-boot:run`

### Frontend

1. Open `d:\pradyun\Kgp\projects\ai-tutor\frontend`
2. Run `npm install`
3. Run `npm run dev`

## Notes

- The backend is configured to call a Gemini-style response API.
- The API key is stored in `backend/src/main/resources/application.properties`.
- The frontend rewrites `/api/*` requests to the Spring Boot backend.
