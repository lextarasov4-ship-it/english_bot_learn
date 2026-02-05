# English Bot Learn

Production-ready MVP Telegram bot for learning English with text + voice flows.

## Features
- Text chat with modes: teacher, chat, roleplay.
- Voice chat: OGG/OPUS -> WAV -> Whisper STT -> OpenAI LLM -> ElevenLabs TTS -> OGG/OPUS.
- User profile with level/mode/goal/explanation language and conversation history.
- PostgreSQL persistence with Flyway migrations.

## Tech stack
- Java 17, Spring Boot, Spring Data JPA, Lombok
- PostgreSQL + Flyway
- Telegram Bot API (`org.telegram:telegrambots`)
- OpenAI Responses API + Whisper
- ElevenLabs TTS
- ffmpeg via `ProcessBuilder`

## Environment variables

| Name | Description |
| --- | --- |
| `TELEGRAM_BOT_TOKEN` | Telegram bot token |
| `TELEGRAM_BOT_USERNAME` | Telegram bot username |
| `OPENAI_API_KEY` | OpenAI API key |
| `OPENAI_MODEL` | LLM model (default `gpt-4.1-mini`) |
| `OPENAI_WHISPER_MODEL` | Whisper model (default `whisper-1`) |
| `ELEVENLABS_API_KEY` | ElevenLabs API key |
| `ELEVENLABS_VOICE_ID` | ElevenLabs voice id |
| `DB_URL` | JDBC URL (default local) |
| `DB_USER` | DB user |
| `DB_PASSWORD` | DB password |
| `FFMPEG_BINARY` | ffmpeg path (default `ffmpeg`) |
| `HISTORY_SIZE` | stored messages count (default `10`) |
| `MAX_VOICE_SECONDS` | voice duration limit (default `60`) |

## Running locally

```bash
mvn spring-boot:run
```

## Running with Docker Compose

```bash
docker compose up --build
```

## Telegram commands
- `/start` — greeting and help
- `/level A1|A2|B1|B2|C1|C2`
- `/language ru|en`
- `/mode chat|teacher|roleplay`
- `/goal travel|work|exam|general`
- `/topic <text>`
- `/reset`

## Notes
- The bot uses OpenAI Responses API and expects JSON format; if parsing fails it falls back to plain text.
- Voice handling uses temporary files that are cleaned after each request.
