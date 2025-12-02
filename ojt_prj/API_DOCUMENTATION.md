# API Documentation - Forum Chat Application

## Table of Contents
1. [Overview](#overview)
2. [Authentication](#authentication)
3. [REST API Endpoints](#rest-api-endpoints)
4. [WebSocket Endpoints](#websocket-endpoints)
5. [Data Models](#data-models)
6. [Error Handling](#error-handling)
7. [Code Examples](#code-examples)

---

## Overview

This is a real-time chat application API built with Spring Boot that supports:
- RESTful HTTP endpoints for chat room and message management
- WebSocket (STOMP) for real-time messaging and video call signaling
- JWT-based authentication
- File upload and management
- Video/audio call signaling

**Base URL**: `http://localhost:8080`  
**WebSocket URL**: `ws://localhost:8080/ws`

---

## Authentication

### JWT Token-Based Authentication

All protected endpoints require a valid JWT token in the `Authorization` header.

#### Header Format
```
Authorization: Bearer <JWT_TOKEN>
```

#### Generate Token

**Internal API** (For Development/Testing):
```
GET /internal/api/v1/gentoken/{userId}
```

**Example Request**:
```bash
curl -X GET "http://localhost:8080/internal/api/v1/gentoken/user-123"
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyLTEyMyIsInJvbGVzIjpbXSwiaWF0IjoxNzMzMTQwMzYwLCJleHAiOjE3MzMyMjY3NjB9...."
}
```

---

## REST API Endpoints

### 1. Chat Room Management

#### Create Chat Room
```
POST /internal/api/v1/chat-rooms
```

**Authentication**: Not required (Internal endpoint)

**Request Body**:
```json
{
  "vipId": "user-vip-123",
  "coachId": "coach-456"
}
```

**Response (200 OK)**:
```json
{
  "id": "room-789",
  "vipId": "user-vip-123",
  "coachId": "coach-456",
  "createdAt": "2025-12-02T10:30:00"
}
```

---

#### Get My Chat Rooms
```
GET /api/v1/chat-rooms/me
```

**Authentication**: ✅ Required (JWT Token)

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
```

**Response (200 OK)**:
```json
[
  {
    "id": "room-789",
    "vipId": "user-vip-123",
    "coachId": "coach-456",
    "createdAt": "2025-12-02T10:30:00"
  },
  {
    "id": "room-790",
    "vipId": "user-vip-124",
    "coachId": "coach-457",
    "createdAt": "2025-12-02T11:00:00"
  }
]
```

**Status Codes**:
- `200 OK`: Successfully retrieved chat rooms
- `401 Unauthorized`: Missing or invalid JWT token

---

### 2. Message History

#### Get Message History
```
GET /api/v1/chat-rooms/{roomId}/messages
```

**Authentication**: ✅ Required (JWT Token)

**Path Parameters**:
- `roomId` (string): The ID of the chat room

**Query Parameters** (Pagination):
- `page` (integer, default: 0): Page number (0-indexed)
- `size` (integer, default: 50): Number of messages per page
- `sort` (string, default: "timestamp,desc"): Sort order

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
```

**Example Request**:
```bash
curl -X GET "http://localhost:8080/api/v1/chat-rooms/room-789/messages?page=0&size=20" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Response (200 OK)**:
```json
{
  "content": [
    {
      "id": "msg-001",
      "roomId": "room-789",
      "senderId": "user-vip-123",
      "timestamp": "2025-12-02T10:35:00",
      "type": "TEXT",
      "content": "Hello, how are you?",
      "fileUrl": null,
      "fileMetadata": null
    },
    {
      "id": "msg-002",
      "roomId": "room-789",
      "senderId": "coach-456",
      "timestamp": "2025-12-02T10:36:00",
      "type": "IMAGE",
      "content": null,
      "fileUrl": "http://192.168.1.10:8080/uploads/images/abc123.jpg",
      "fileMetadata": {
        "fileName": "screenshot.jpg",
        "fileSize": 245678,
        "contentType": "image/jpeg"
      }
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 150,
    "totalPages": 8
  }
}
```

**Status Codes**:
- `200 OK`: Successfully retrieved messages
- `401 Unauthorized`: Missing or invalid JWT token

---

### 3. File Upload

#### Upload File
```
POST /api/v1/files/upload
```

**Authentication**: ✅ Required (JWT Token)

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: multipart/form-data
```

**Form Parameters**:
- `file` (file, required): The file to upload

**Supported File Types**:

| Category | MIME Types | Max Size |
|----------|-----------|----------|
| Images | `image/*` | 25 MB |
| Audio | `audio/*` | 25 MB |
| Documents | `application/pdf`, `.docx`, `.xlsx`, `application/zip` | 25 MB |

**Example Request** (using cURL):
```bash
curl -X POST "http://localhost:8080/api/v1/files/upload" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -F "file=@/path/to/image.jpg"
```

**Response (200 OK)**:
```json
{
  "fileUrl": "http://192.168.1.10:8080/uploads/images/abc123.jpg",
  "metadata": {
    "fileName": "image.jpg",
    "fileSize": 245678,
    "contentType": "image/jpeg"
  }
}
```

**Status Codes**:
- `200 OK`: File uploaded successfully
- `400 Bad Request`: Invalid file type or empty file
- `401 Unauthorized`: Missing or invalid JWT token
- `413 Payload Too Large`: File exceeds 25 MB limit
- `500 Internal Server Error`: Server-side upload error

**File Storage**:
- Images: `uploads/images/`
- Audio: `uploads/audio/`
- Documents: `uploads/documents/`

---

## WebSocket Endpoints

### WebSocket Connection

Connect to the WebSocket server using STOMP protocol:

```
ws://localhost:8080/ws
```

**Authentication**: ✅ Required (X-User-Id Header)

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({
  'X-User-ID': 'user-123'
}, function(frame) {
  console.log('Connected:', frame);
});
```

---

### 1. Send Chat Message

**Destination**:
```
/app/chat.sendMessage/{roomId}
```

**Message Format**:
```json
{
  "type": "TEXT|IMAGE|VOICE|FILE",
  "content": "Message text (for TEXT type)",
  "fileUrl": "http://...",
  "fileMetadata": {
    "fileName": "file.jpg",
    "fileSize": 245678,
    "contentType": "image/jpeg"
  }
}
```

**Message Types**:
- `TEXT`: Plain text message
- `IMAGE`: Image message
- `VOICE`: Voice/audio message
- `FILE`: Document/file message

**Example - Send Text Message**:
```javascript
stompClient.send(
  "/app/chat.sendMessage/room-789",
  {},
  JSON.stringify({
    type: "TEXT",
    content: "Hello, how are you?"
  })
);
```

**Example - Send Image Message**:
```javascript
stompClient.send(
  "/app/chat.sendMessage/room-789",
  {},
  JSON.stringify({
    type: "IMAGE",
    fileUrl: "http://192.168.1.10:8080/uploads/images/abc123.jpg",
    fileMetadata: {
      fileName: "screenshot.jpg",
      fileSize: 245678,
      contentType: "image/jpeg"
    }
  })
);
```

**Subscribe to Messages**:
```javascript
stompClient.subscribe('/topic/room/room-789', function(message) {
  const messageResponse = JSON.parse(message.body);
  console.log('New message:', messageResponse);
});
```

---

### 2. Video/Audio Call Signaling

**Destination**:
```
/app/call.signal/{roomId}
```

**Message Format**:
```json
{
  "type": "offer|answer|ice-candidate",
  "payload": {
    "sdp": "v=0\no=...",
    "candidate": "candidate:...",
    "sdpMLineIndex": 0,
    "sdpMid": "0"
  }
}
```

**Supported Signal Types**:

| Type | Usage | Payload |
|------|-------|---------|
| `offer` | Initiator sends WebRTC offer | SDP object |
| `answer` | Recipient responds with answer | SDP object |
| `ice-candidate` | Exchange ICE candidates | ICE candidate object |

**Example - Send Offer**:
```javascript
const offer = await peerConnection.createOffer();
await peerConnection.setLocalDescription(offer);

stompClient.send(
  "/app/call.signal/room-789",
  {},
  JSON.stringify({
    type: "offer",
    payload: { sdp: offer.sdp }
  })
);
```

**Example - Send ICE Candidate**:
```javascript
peerConnection.onicecandidate = function(event) {
  if (event.candidate) {
    stompClient.send(
      "/app/call.signal/room-789",
      {},
      JSON.stringify({
        type: "ice-candidate",
        payload: {
          candidate: event.candidate.candidate,
          sdpMLineIndex: event.candidate.sdpMLineIndex,
          sdpMid: event.candidate.sdpMid
        }
      })
    );
  }
};
```

**Subscribe to Signaling Messages**:
```javascript
stompClient.subscribe('/topic/call/room-789', function(message) {
  const signalingData = JSON.parse(message.body);
  console.log('Signal type:', signalingData.type);
  console.log('Sender:', signalingData.senderId);
});
```

---

## Data Models

### ChatRoomResponse
```json
{
  "id": "string",
  "vipId": "string",
  "coachId": "string",
  "createdAt": "ISO-8601 timestamp"
}
```

### MessageResponse
```json
{
  "id": "string (UUID)",
  "roomId": "string",
  "senderId": "string",
  "timestamp": "ISO-8601",
  "type": "TEXT | IMAGE | VOICE | FILE",
  "content": "string or null",
  "fileUrl": "string or null",
  "fileMetadata": {
    "fileName": "string",
    "fileSize": "number (bytes)",
    "contentType": "string (MIME type)"
  }
}
```

### FileUploadResponse
```json
{
  "fileUrl": "string (full URL to file)",
  "metadata": {
    "fileName": "string",
    "fileSize": "number",
    "contentType": "string"
  }
}
```

### SendMessageRequest
```json
{
  "type": "TEXT | IMAGE | VOICE | FILE",
  "content": "string (for TEXT type only)",
  "fileUrl": "string (for IMAGE, VOICE, FILE)",
  "fileMetadata": {
    "fileName": "string",
    "fileSize": "number",
    "contentType": "string"
  }
}
```

### CreateChatRoomRequest
```json
{
  "vipId": "string",
  "coachId": "string"
}
```

---

## Error Handling

### HTTP Status Codes

| Status | Meaning | Common Causes |
|--------|---------|---------------|
| `200 OK` | Request successful | N/A |
| `400 Bad Request` | Invalid request data | Missing fields, wrong data type |
| `401 Unauthorized` | Authentication failed | Missing or invalid JWT token |
| `404 Not Found` | Resource not found | Invalid room ID |
| `413 Payload Too Large` | File too large | File exceeds 25 MB limit |
| `500 Internal Server Error` | Server error | Database error, unexpected exception |

### Error Response Format
```json
{
  "timestamp": "2025-12-02T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid file type"
}
```

---

## Code Examples

### JavaScript - REST API

#### Get My Chat Rooms
```javascript
const token = 'your-jwt-token';

fetch('http://localhost:8080/api/v1/chat-rooms/me', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
  .then(response => response.json())
  .then(data => console.log('Chat rooms:', data))
  .catch(error => console.error('Error:', error));
```

#### Upload File
```javascript
const uploadFile = async (file, token) => {
  const formData = new FormData();
  formData.append('file', file);

  const response = await fetch('http://localhost:8080/api/v1/files/upload', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });

  return response.json();
};
```

### JavaScript - WebSocket

#### Connect and Chat
```javascript
const SockJS = require('sockjs-client');
const Stomp = require('stompjs');

const stompClient = Stomp.over(new SockJS('http://localhost:8080/ws'));

stompClient.connect(
  { 'X-User-ID': 'user-123' },
  (frame) => {
    console.log('Connected');

    // Subscribe to messages
    stompClient.subscribe('/topic/room/room-789', (message) => {
      console.log('Message received:', JSON.parse(message.body));
    });

    // Send message
    stompClient.send(
      '/app/chat.sendMessage/room-789',
      {},
      JSON.stringify({
        type: 'TEXT',
        content: 'Hello!'
      })
    );
  }
);
```

#### Video Call Setup
```javascript
const roomId = 'room-789';
let peerConnection;

const initializePeerConnection = async () => {
  peerConnection = new RTCPeerConnection({
    iceServers: [{ urls: ['stun:stun.l.google.com:19302'] }]
  });

  peerConnection.onicecandidate = (event) => {
    if (event.candidate) {
      stompClient.send(
        `/app/call.signal/${roomId}`,
        {},
        JSON.stringify({
          type: 'ice-candidate',
          payload: {
            candidate: event.candidate.candidate,
            sdpMLineIndex: event.candidate.sdpMLineIndex,
            sdpMid: event.candidate.sdpMid
          }
        })
      );
    }
  };
};

// Subscribe to signaling
stompClient.subscribe(`/topic/call/${roomId}`, async (message) => {
  const data = JSON.parse(message.body);

  if (data.type === 'offer') {
    const offer = new RTCSessionDescription({ type: 'offer', sdp: data.payload.sdp });
    await peerConnection.setRemoteDescription(offer);

    const answer = await peerConnection.createAnswer();
    await peerConnection.setLocalDescription(answer);

    stompClient.send(
      `/app/call.signal/${roomId}`,
      {},
      JSON.stringify({
        type: 'answer',
        payload: { sdp: answer.sdp }
      })
    );
  }
});
```

### cURL Examples

#### Generate Token
```bash
curl -X GET "http://localhost:8080/internal/api/v1/gentoken/user-123"
```

#### Get Chat Rooms
```bash
curl -X GET "http://localhost:8080/api/v1/chat-rooms/me" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

#### Get Message History
```bash
curl -X GET "http://localhost:8080/api/v1/chat-rooms/room-789/messages?page=0&size=20" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

#### Upload File
```bash
curl -X POST "http://localhost:8080/api/v1/files/upload" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -F "file=@/path/to/file.jpg"
```

---

## Summary

| Endpoint | Method | Auth | Purpose |
|----------|--------|------|---------|
| `/internal/api/v1/gentoken/{userId}` | GET | No | Generate JWT token |
| `/internal/api/v1/chat-rooms` | POST | No | Create chat room |
| `/api/v1/chat-rooms/me` | GET | Yes | Get user's chat rooms |
| `/api/v1/chat-rooms/{roomId}/messages` | GET | Yes | Get message history |
| `/api/v1/files/upload` | POST | Yes | Upload file |
| `/app/chat.sendMessage/{roomId}` | WS | Yes | Send chat message |
| `/app/call.signal/{roomId}` | WS | Yes | Send call signaling |

---

**Last Updated**: December 2, 2025  
**Version**: 1.0

