# WebMe v2

Full-stack real-time messaging platform with AI-powered features and Arknights-inspired dark-industrial UI.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | Vue 3.5, TypeScript 6.0, Vite 8, Pinia 3, GSAP 3.15, STOMP.js 7.3 |
| Backend | Java 17, Spring Boot 3.4, Spring Security, STOMP WebSocket |
| Database | MySQL 8.0 (Flyway migrations) |
| Cache | Redis 7 (presence, typing, rate limiting, AI cache, call state) |
| AI | OpenAI-compatible API (smart reply, summarize, translate, grammar, tone) |
| Design | Custom 17-component Arknights/Hypergryph design system |

## Features

### Messaging
- Private and group chat with real-time WebSocket delivery
- Reply/quote, forward, edit (15-min window), soft delete
- Emoji reactions, read receipts, typing indicators
- Pinned messages
- AES-256-GCM message encryption at rest

### Rich Media
- Image and file upload with preview
- Voice message recording and playback
- Video message support
- Sticker packs

### AI Features
- **Smart Reply** -- context-aware reply suggestions
- **Conversation Summary** -- summarize chat history
- **Translation** -- translate messages to any language
- **Grammar Check** -- fix spelling and grammar errors
- **Tone Adjustment** -- rewrite in formal/casual/friendly tone
- **Topic Analysis** -- extract topics and sentiment from conversations
- Redis-cached responses (5 min TTL), 30 req/min rate limit per user
- Graceful fallbacks when AI is disabled or unavailable

### Social Feed
- Moments/Timeline with text + image posts
- Like and comment system
- Privacy controls (Public/Friends/Private)

### Communication
- WebRTC video and voice calls
- Screen sharing
- Call signaling via WebSocket

### User System
- JWT authentication (JJWT 0.12, 24h expiry)
- Friend request/accept/decline
- Group management with role hierarchy (Owner/Admin/Member)
- User profiles with avatar, bio, status message
- Online presence tracking (Redis heartbeat)

### Admin Dashboard
- User and group CRUD management
- Platform statistics with ECharts visualizations
- Friend relationship graph

## Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Docker and Docker Compose

### 1. Configure Environment

```bash
cp .env.example .env
# Edit .env and set at minimum:
#   DB_PASSWORD=your_db_password
#   JWT_SECRET=your_jwt_secret_32_chars_min
#   AES_KEY_BASE64=your_base64_32_byte_key
```

### 2. Start Infrastructure

```bash
cd infra
docker compose up -d
```

This starts MySQL 8.0 (port 3307) and Redis 7 (port 6379).

### 3. Start Backend

```bash
cd server
./mvnw spring-boot:run
```

Server starts at http://localhost:8080. Flyway auto-creates the schema on first run.

### 4. Start Frontend

```bash
cd web
npm install
npm run dev
```

Frontend starts at http://localhost:5173 with API proxy to the backend.

### Windows Quick Start

```bash
start.bat
```

Launches Docker, backend, and frontend in one command.

## Testing

### Backend (95 tests)

```bash
cd server
./mvnw test
```

Covers: JWT token lifecycle, AES encryption roundtrip, AI service fallbacks and caching, global exception handling (400/401/429/500), API response DTOs.

### Frontend (16 tests)

```bash
cd web
npm test
```

Covers: AI composable (smart reply, summarize, translate), chat store (message append, dedup, reactions), API service structure.

## Project Structure

```
webme_v2/
  infra/                    # Docker infrastructure
    docker-compose.yml      # MySQL + Redis
    mysql-init/             # DB initialization
  server/                   # Spring Boot backend
    src/main/java/com/webme/
      auth/                 # JWT login/register
      security/             # JWT filter, AES encryption, SecurityConfig
      message/              # ChatMessage entity, history, persistence
      websocket/            # STOMP config, chat WS controller
      ai/                   # AI service (6 features), config, controller
      friend/               # Friend request system
      group/                # Group chat management
      moment/               # Social feed
      call/                 # WebRTC signaling
      file/                 # File upload/storage
      presence/             # Redis-based online presence
      rate/                 # Rate limiter
      reaction/             # Emoji reactions
      readreceipt/          # Read tracking
      notification/         # In-app notifications
      admin/                # Admin dashboard
      common/               # Shared DTOs, exception handler
    src/main/resources/
      application.yml       # Spring config
      db/migration/          # Flyway SQL migrations
    src/test/                # 95 unit tests (5 test classes)
  web/                       # Vue 3 frontend
    src/
      views/                 # 10 page views
      components/            # 18 chat + settings + common components
      stores/                # 7 Pinia stores
      composables/           # 9 composables (AI, WebRTC, voice, GSAP...)
      services/              # API client, WebSocket, call service
      design-system/         # 17 Ak* components + design tokens
      types/                 # TypeScript interfaces
    src/**/__tests__/        # 16 unit tests (3 test files)
```

## Design System

Arknights/Hypergryph dark-industrial aesthetic:

| Token | Value |
|-------|-------|
| Background primary | `#0a0a0a` |
| Background secondary | `#1a1a2e` |
| Background tertiary | `#16213e` |
| Accent cyan | `#00f0ff` |
| Accent orange | `#ff6600` |
| Panels | Glass-morphism with `backdrop-filter: blur` |
| HUD elements | Angular `clip-path` tactical frames |
| Animations | GSAP cinematic page transitions, 3D perspective |

17 reusable components: AkAvatar, AkBadge, AkButton, AkContextMenu, AkDialog, AkDropdown, AkEmojiPicker, AkIcon, AkInfiniteScroll, AkInput, AkPanel, AkProgress, AkSkeleton, AkSwitch, AkTabs, AkTextarea, AkToast.

## API Overview

| Module | Endpoints |
|--------|-----------|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Messages | `GET /api/messages/private/{id}`, `GET /api/messages/group/{id}` |
| Friends | `GET /api/friends`, `POST /api/friends/request/{id}`, `POST /api/friends/accept/{id}` |
| Groups | `GET /api/groups`, `POST /api/groups`, `GET /api/groups/{id}/members` |
| Files | `POST /api/files/upload`, `GET /api/files/{id}` |
| Moments | `POST /api/moments`, `GET /api/moments`, `POST /api/moments/{id}/like` |
| AI | `POST /api/ai/smart-reply`, `/summarize`, `/translate`, `/grammar-check`, `/tone-adjust`, `/analyze` |
| Notifications | `GET /api/notifications`, `GET /api/notifications/count` |
| Admin | `GET /api/admin/stats`, `GET /api/admin/users`, `GET /api/admin/groups` |

Full API reference with request/response schemas: [docs/API.md](docs/API.md)

## WebSocket Topics

| Topic | Direction | Purpose |
|-------|-----------|---------|
| `/app/chat/send` | C -> S | Send message |
| `/topic/priv.{userId}` | S -> C | Private message |
| `/topic/group.{groupId}` | S -> C | Group message |
| `/topic/typing.{userId}` | S -> C | Typing indicator |
| `/topic/read.{userId}` | S -> C | Read receipt |
| `/topic/reaction.{userId}` | S -> C | Reaction update |
| `/topic/notification.{userId}` | S -> C | Notification |
| `/topic/call.{userId}` | S -> C | Call signaling |
| `/topic/presence` | S -> C | Online presence |

## Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `DB_PASSWORD` | Yes | -- | MySQL root password |
| `JWT_SECRET` | Yes | -- | JWT signing secret (32+ bytes) |
| `AES_KEY_BASE64` | Yes | -- | Base64-encoded 32-byte AES key |
| `AI_API_KEY` | No | -- | OpenAI-compatible API key |
| `AI_BASE_URL` | No | `https://api.openai.com/v1` | AI API base URL |
| `AI_MODEL` | No | `gpt-4o-mini` | Model name |
| `AI_ENABLED` | No | `false` | Enable AI features |
| `APP_CORS_ALLOWED_ORIGINS` | No | `http://localhost:5173` | Comma-separated CORS origins |

See [.env.example](.env.example) for the full list.

## License

Private project. All rights reserved.
