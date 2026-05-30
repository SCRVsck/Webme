# WebMe v2 - Real-time IM Platform

A full-stack real-time messaging application with Arknights/Hypergryph dark-industrial design aesthetic.

## Tech Stack

- **Frontend**: Vue 3 + TypeScript + Vite + Pinia + GSAP
- **Backend**: Java 17 + Spring Boot 3.2 + Spring Security + STOMP WebSocket
- **Database**: MySQL 8.0 (Flyway migrations)
- **Cache**: Redis 7 (presence, typing, rate limiting, call state)
- **Design**: Custom Arknights-style component library (17 Ak* components)

## Features

### Core Messaging
- Private and group chat with real-time delivery
- Message reply/quote, forward, edit (15-min window), soft delete
- Emoji reactions on messages
- Read receipts (sent/delivered/read states)
- Typing indicators with GSAP animation
- Pinned messages
- AES-256-GCM message encryption at rest

### Rich Media
- Image/file upload with preview
- Voice message recording
- Video message support
- Sticker packs

### Social
- Moments/Timeline social feed
- Post with text + images
- Like and comment system
- Privacy controls (Public/Friends/Private)

### Communication
- WebRTC video/voice calls
- Screen sharing
- Call signaling via WebSocket

### User System
- JWT authentication (24h expiry)
- Friend request/accept system
- Group management with role hierarchy (Owner/Admin/Member)
- User profiles with avatar, bio, status message
- Online presence tracking (Redis heartbeat)

### Admin
- User/group CRUD management
- Platform statistics dashboard
- Friend relationship graph

## Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Docker + Docker Compose

### 1. Start Infrastructure


### 2. Start Backend


### 3. Start Frontend


Frontend: http://localhost:5173
Backend: http://localhost:8080

## Project Structure



## Design System

Arknights/Hypergryph dark-industrial aesthetic:
- Backgrounds: #0a0a0a, #1a1a2e, #16213e
- Accents: Cyan #00f0ff, Orange #ff6600
- Glass-morphism panels with backdrop-filter blur
- Angular clip-path tactical HUD elements
- GSAP cinematic animations

## API Endpoints

### Auth
-  - Register
-  - Login

### Messages
-  - Private history
-  - Group history

### Friends
-  - List friends
-  - Send request
-  - Accept

### Groups
-  - List groups
-  - Create group
-  - Members

### Files
-  - Upload file
-  - Serve file

### Moments
-  - Create moment
-  - Get feed
-  - Toggle like

### Notifications
-  - List
-  - Count

## WebSocket Topics

| Topic | Direction | Purpose |
|-------|-----------|--------|
| /app/chat/send | C->S | Send message |
| /topic/priv.{userId} | S->C | Private message |
| /topic/group.{groupId} | S->C | Group message |
| /topic/typing.{userId} | S->C | Typing indicator |
| /topic/read.{userId} | S->C | Read receipt |
| /topic/reaction.{userId} | S->C | Reaction update |
| /topic/notification.{userId} | S->C | Notification |
| /topic/call.{userId} | S->C | Call signaling |
