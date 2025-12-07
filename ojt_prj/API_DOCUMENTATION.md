# 📚 API DOCUMENTATION - OJT_PRJ

> **Version:** 1.0.0  
> **Last Updated:** 2025-12-07  
> **Base URL:** `https://your-api-gateway-url.amazonaws.com` (Production)  
> **Local URL:** `http://localhost:8080` (Development)

---

## 📋 MỤC LỤC

1. [Authentication](#1-authentication)
2. [REST API Endpoints](#2-rest-api-endpoints)
3. [WebSocket/STOMP API](#3-websocketstomp-api)
4. [Data Models](#4-data-models)
5. [Error Codes](#5-error-codes)

---
# BUSINESS RULES - HỆ THỐNG CHAT

## 1. QUẢN LÝ VIP PACKAGE & COACH SELECTION

### 1.1. Mua Gói VIP
- **BR-001**: User phải mua gói VIP trước khi có thể chọn coach
- **BR-002**: Sau khi mua gói VIP thành công, user mới có quyền chọn coach
- **BR-003**: VIP package được quản lý bởi hệ thống payment (external service)

### 1.2. Chọn Coach
- **BR-004**: Sau khi mua gói VIP, user có thể chọn coach từ danh sách available coaches
- **BR-005**: Một coach tối đa được gán cho 3 user (VIP)
- **BR-006**: Coach nào đã đủ 3 user thì **KHÔNG** hiển thị trong danh sách available coaches
- **BR-007**: Coach nào chưa đủ 3 user (ví dụ: 0/3, 1/3, 2/3) thì **HIỂN THỊ** trong danh sách available coaches
- **BR-008**: Khi user chọn coach, hệ thống sẽ tạo Chat Room tự động giữa user (VIP) và coach đã chọn

### 1.3. Available Coaches API
- **BR-009**: API lấy danh sách available coaches chỉ hiển thị các coach chưa đủ 3 user
- **BR-010**: Response bao gồm thông tin coach và số lượng user hiện tại (ví dụ: 2/3)
- **BR-011**: API yêu cầu xác thực JWT (`/api/v1/coaches/available`)

---

## 2. QUẢN LÝ CHAT ROOM (PHÒNG CHAT)

### 2.1. Tạo Chat Room
- **BR-012**: Một Chat Room chỉ được tạo giữa 2 người: VIP (vipId) và Coach (coachId)
- **BR-013**: Chat Room được tạo tự động khi user chọn coach (sau khi mua gói VIP)
- **BR-014**: Chat Room ID được tự động tạo bằng UUID dạng String
- **BR-015**: Chat Room được lưu trữ trong MongoDB collection `chat_rooms`
- **BR-016**: Thời gian tạo (createdAt) được tự động gán khi tạo Chat Room
- **BR-017**: API tạo Chat Room có thể được gọi từ:
  - Internal service (`/internal/api/v1/chat-rooms`)
  - Public API với vipId từ JWT token (`/api/v1/chat-rooms`)

### 2.2. Truy vấn Chat Room
- **BR-018**: Người dùng chỉ có thể xem danh sách Chat Room mà họ tham gia (là VIP hoặc Coach)
- **BR-019**: API lấy danh sách Chat Room yêu cầu xác thực JWT (`/api/v1/chat-rooms/me`)

### 2.3. Xác thực quyền truy cập
- **BR-020**: Khi lấy lịch sử tin nhắn, hệ thống cần kiểm tra người dùng có phải là thành viên của Chat Room (TODO: chưa implement)
- **BR-021**: Khi tạo Chat Room, hệ thống cần kiểm tra coach chưa đủ 3 user (TODO: cần validate)

---

## 3. QUẢN LÝ TIN NHẮN (MESSAGE)

### 2.1. Loại tin nhắn
- **BR-009**: Hệ thống hỗ trợ 4 loại tin nhắn:
  - `TEXT`: Tin nhắn văn bản
  - `IMAGE`: Tin nhắn hình ảnh
  - `VOICE`: Tin nhắn giọng nói
  - `FILE`: Tin nhắn file tài liệu

### 2.2. Gửi tin nhắn
- **BR-010**: Tin nhắn TEXT phải có trường `content` (không null)
- **BR-011**: Tin nhắn IMAGE, VOICE, FILE phải có:
  - `fileUrl`: URL của file đã upload
  - `fileMetadata`: Thông tin metadata của file (tên gốc, kích thước, MIME type)
- **BR-012**: Mỗi tin nhắn phải gắn với một `roomId` hợp lệ
- **BR-013**: Mỗi tin nhắn phải có `senderId` (lấy từ JWT token đã xác thực)
- **BR-014**: Timestamp của tin nhắn được tự động gán khi tạo
- **BR-015**: Message ID được tự động tạo bằng UUID dạng String
- **BR-016**: Tin nhắn được gửi qua WebSocket real-time (`/chat.sendMessage/{roomId}`)
- **BR-017**: Tin nhắn được lưu vào MongoDB collection `messages` trước khi broadcast

### 2.3. Lấy lịch sử tin nhắn
- **BR-018**: Lịch sử tin nhắn được phân trang (pagination) với mặc định 50 tin nhắn/trang
- **BR-019**: Tin nhắn được sắp xếp theo thời gian giảm dần (mới nhất trước)
- **BR-020**: API lấy lịch sử yêu cầu xác thực JWT (`/api/v1/chat-rooms/{roomId}/messages`)

---

## 4. QUẢN LÝ FILE UPLOAD

### 4.1. Loại file được hỗ trợ
- **BR-028**: Hệ thống hỗ trợ upload 3 loại file:
  - **Image**: File hình ảnh (MIME type bắt đầu với `image/`)
  - **Audio**: File âm thanh (MIME type bắt đầu với `audio/`)
  - **Document**: File tài liệu với các MIME type:
    - `application/pdf`
    - `application/msword` (.doc)
    - `application/vnd.openxmlformats-officedocument.wordprocessingml.document` (.docx)
    - `application/vnd.ms-excel` (.xls)
    - `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` (.xlsx)
    - `application/zip`

### 4.2. Giới hạn file
- **BR-029**: Kích thước file tối đa: 25MB
- **BR-030**: Kích thước request tối đa: 25MB

### 4.3. Lưu trữ file
- **BR-031**: File được lưu trong thư mục `uploads/` với cấu trúc:
  - `uploads/images/`: Hình ảnh
  - `uploads/audio/`: File âm thanh
  - `uploads/documents/`: File tài liệu
- **BR-032**: Tên file được đổi thành UUID + extension gốc để tránh trùng lặp
- **BR-033**: File URL được tạo dựa trên `app.server.address` trong config

### 4.4. File Metadata
- **BR-034**: Mỗi file upload trả về metadata gồm:
  - `originalName`: Tên file gốc
  - `size`: Kích thước file (bytes)
  - `mimeType`: MIME type của file

### 4.5. Validation
- **BR-035**: File không được để trống
- **BR-036**: File có MIME type không được hỗ trợ sẽ bị từ chối

---

## 6. BẢO MẬT & XÁC THỰC

### 5.1. JWT Authentication
- **BR-037**: Tất cả API (trừ internal) yêu cầu JWT token trong header `Authorization: Bearer <token>`
- **BR-038**: JWT token có thời gian hết hạn (mặc định 24 giờ = 86400000ms)
- **BR-039**: JWT secret key phải được cấu hình trong `application.properties`

### 5.2. WebSocket Authentication
- **BR-040**: WebSocket connection yêu cầu JWT token trong header `Authorization` khi CONNECT
- **BR-041**: Nếu không có token hoặc token không hợp lệ, kết nối WebSocket sẽ bị từ chối
- **BR-042**: UserPrincipal được extract từ JWT token và gắn vào WebSocket session

### 5.3. Authorization
- **BR-043**: Người dùng chỉ có thể gửi tin nhắn với `senderId` của chính họ (lấy từ JWT)
- **BR-044**: Người dùng chỉ có thể xem Chat Room mà họ là thành viên

---

## 7. CẤU TRÚC DỮ LIỆU

### 6.1. Database
- **BR-045**: Hệ thống sử dụng MongoDB làm database chính
- **BR-046**: Connection string được cấu hình trong `spring.data.mongodb.uri`
- **BR-047**: Database name: `ojt_prj_db` (mặc định)

### 6.2. Collections
- **BR-048**: `chat_rooms`: Lưu thông tin phòng chat
- **BR-049**: `messages`: Lưu tin nhắn

### 6.3. ID Format
- **BR-051**: Tất cả ID sử dụng kiểu String (UUID dạng string)
- **BR-052**: ID được tạo tự động bằng `UUID.randomUUID().toString()`

---

## 8. WEBSOCKET & REAL-TIME

### 7.1. WebSocket Endpoint
- **BR-053**: WebSocket endpoint: `/ws`
- **BR-054**: STOMP protocol được sử dụng cho WebSocket messaging

### 7.2. Message Topics
- **BR-055**: Tin nhắn chat được broadcast đến topic: `/topic/room/{roomId}`

### 7.3. Message Mappings
- **BR-057**: Gửi tin nhắn: `/chat.sendMessage/{roomId}`

---

## 9. LOGGING & MONITORING

### 8.1. Logging
- **BR-059**: Hệ thống log chi tiết các hoạt động WebSocket (TRACE level)
- **BR-060**: Log các lỗi xác thực và xử lý tin nhắn

### 8.2. Health Check
- **BR-061**: Spring Boot Actuator được cấu hình cho health check
- **BR-062**: Endpoints: `/actuator/health`, `/actuator/info`

---

## 10. CẤU HÌNH HỆ THỐNG

### 9.1. Server
- **BR-063**: Server port mặc định: 8080
- **BR-064**: Server address được cấu hình trong `app.server.address` (dùng cho file URL)

### 9.2. Multipart
- **BR-065**: Max file size: 25MB
- **BR-066**: Max request size: 25MB

---

## 11. RÀNG BUỘC & VALIDATION

### 10.1. Chat Room
- **BR-067**: `vipId` và `coachId` không được null khi tạo Chat Room
- **BR-068**: `vipId` và `coachId` phải khác nhau (TODO: cần validate)

### 10.2. Message
- **BR-069**: `roomId` phải tồn tại trong hệ thống
- **BR-070**: `senderId` phải là thành viên của `roomId` (TODO: cần validate)
- **BR-071**: Tin nhắn TEXT phải có `content` không rỗng
- **BR-072**: Tin nhắn IMAGE/VOICE/FILE phải có `fileUrl` và `fileMetadata`

### 10.3. File Upload
- **BR-073**: File không được rỗng
- **BR-074**: File size không được vượt quá 25MB
- **BR-075**: MIME type phải được hỗ trợ

---

## 12. TODO - CẦN IMPLEMENT

### 11.1. Validation
- **TODO-001**: Validate người dùng là thành viên của Chat Room khi lấy lịch sử tin nhắn
- **TODO-002**: Validate `vipId` và `coachId` khác nhau khi tạo Chat Room
- **TODO-003**: Validate `senderId` là thành viên của `roomId` khi gửi tin nhắn

### 11.2. Error Handling
- **TODO-006**: Implement error handling cho các trường hợp lỗi
- **TODO-007**: Implement validation exceptions với thông báo rõ ràng

---

## 13. QUY TẮC NGHIỆP VỤ TỔNG QUÁT

### 12.1. Quyền truy cập
- **BR-076**: Chỉ thành viên của Chat Room mới có thể xem và gửi tin nhắn trong phòng đó
- **BR-077**: Chỉ người dùng đã xác thực mới có thể sử dụng các tính năng của hệ thống

### 12.2. Tính toàn vẹn dữ liệu
- **BR-078**: Mọi tin nhắn phải được lưu vào database trước khi broadcast
- **BR-079**: File URL phải hợp lệ và có thể truy cập được

### 12.3. Hiệu năng
- **BR-080**: Lịch sử tin nhắn được phân trang để tối ưu hiệu năng
- **BR-081**: File được lưu trữ local để giảm chi phí storage

---

**Lưu ý**: Tài liệu này được tạo dựa trên phân tích codebase hiện tại. Một số business rules có thể cần được bổ sung hoặc điều chỉnh khi hệ thống phát triển.


## 1. AUTHENTICATION

### 1.1. Overview

Hệ thống sử dụng **AWS Cognito** để xác thực người dùng. API Gateway sẽ validate JWT token trước khi forward request đến backend.

### 1.2. Headers Required

```http
Authorization: Bearer <cognito-jwt-token>
Content-Type: application/json
```

### 1.3. User Roles

Hệ thống hỗ trợ 3 roles:
- `ADMIN` - Quản trị viên
- `COACH` - Huấn luyện viên
- `CUSTOMER` - Khách hàng (VIP)

**Lưu ý:** Roles được lấy từ Cognito Groups (`cognito:groups` claim trong JWT token).

---

## 2. REST API ENDPOINTS

### 2.1. Coach APIs

#### 2.1.1. Get Available Coaches

Lấy danh sách các coach còn có thể nhận thêm user (chưa đủ 3 user).

**Endpoint:** `GET /api/v1/coaches/available`

**Authentication:** ✅ Required

**Query Parameters:** None

**Response:** `200 OK`
```json
[
  {
    "coachId": "coach-456",
    "coachName": "Coach John",
    "currentUsers": 2,
    "maxUsers": 3,
    "available": true
  },
  {
    "coachId": "coach-789",
    "coachName": "Coach Jane",
    "currentUsers": 1,
    "maxUsers": 3,
    "available": true
  }
]
```

**Business Rules:**
- Chỉ hiển thị các coach có `currentUsers < 3`
- Coach nào đã đủ 3 user (`currentUsers = 3`) sẽ không xuất hiện trong danh sách
- Response hiển thị số lượng user hiện tại (ví dụ: 2/3)

**Error Responses:**
- `401 Unauthorized` - Missing or invalid token
- `500 Internal Server Error` - Server error

---

### 2.2. Chat Room APIs

#### 2.2.1. Create Chat Room (Internal)

Tạo một phòng chat mới giữa VIP và Coach (Internal API).

Tạo một phòng chat mới giữa VIP và Coach.

**Endpoint:** `POST /internal/api/v1/chat-rooms`

**Authentication:** ❌ Không cần (Internal API)

**Request Body:**
```json
{
  "vipId": "user-123",
  "coachId": "coach-456"
}
```

**Response:** `200 OK`
```json
{
  "id": "room-uuid-123",
  "vipId": "user-123",
  "coachId": "coach-456",
  "createdAt": "2025-12-07T10:30:00"
}
```

**Error Responses:**
- `400 Bad Request` - Invalid request body
- `500 Internal Server Error` - Server error

---

#### 2.2.2. Create Chat Room (Public)

Tạo một phòng chat mới sau khi user đã mua gói VIP và chọn coach.

**Endpoint:** `POST /api/v1/chat-rooms`

**Authentication:** ✅ Required

**Request Body:**
```json
{
  "coachId": "coach-456"
}
```

**Lưu ý:** `vipId` sẽ được lấy tự động từ JWT token (user hiện tại).

**Response:** `200 OK`
```json
{
  "id": "room-uuid-123",
  "vipId": "user-123",
  "coachId": "coach-456",
  "createdAt": "2025-12-07T10:30:00"
}
```

**Business Rules:**
- User phải đã mua gói VIP trước khi có thể tạo Chat Room
- Coach phải còn available (chưa đủ 3 user)
- Nếu coach đã đủ 3 user, sẽ trả về lỗi `400 Bad Request`

**Error Responses:**
- `400 Bad Request` - Coach đã đủ 3 user hoặc invalid request body
- `401 Unauthorized` - Missing or invalid token
- `403 Forbidden` - User chưa mua gói VIP
- `500 Internal Server Error` - Server error

---

#### 2.2.3. Get My Chat Rooms

Lấy danh sách tất cả phòng chat của user hiện tại.

**Endpoint:** `GET /api/v1/chat-rooms/me`

**Authentication:** ✅ Required

**Query Parameters:** None

**Response:** `200 OK`
```json
[
  {
    "id": "room-uuid-123",
    "vipId": "user-123",
    "coachId": "coach-456",
    "createdAt": "2025-12-07T10:30:00"
  },
  {
    "id": "room-uuid-456",
    "vipId": "user-123",
    "coachId": "coach-789",
    "createdAt": "2025-12-07T11:00:00"
  }
]
```

**Error Responses:**
- `401 Unauthorized` - Missing or invalid token
- `500 Internal Server Error` - Server error

---

#### 2.2.4. Get Message History

Lấy lịch sử tin nhắn của một phòng chat.

**Endpoint:** `GET /api/v1/chat-rooms/{roomId}/messages`

**Authentication:** ✅ Required

**Path Parameters:**
- `roomId` (String, required) - ID của phòng chat

**Query Parameters:**
- `page` (Integer, optional, default: 0) - Số trang (0-indexed)
- `size` (Integer, optional, default: 50) - Số lượng items mỗi trang
- `sort` (String, optional, default: "timestamp,desc") - Sắp xếp

**Example:**
```
GET /api/v1/chat-rooms/room-uuid-123/messages?page=0&size=20&sort=timestamp,desc
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": "msg-uuid-1",
      "roomId": "room-uuid-123",
      "senderId": "user-123",
      "timestamp": "2025-12-07T10:35:00",
      "type": "TEXT",
      "content": "Hello, how are you?",
      "fileUrl": null,
      "fileMetadata": null
    },
    {
      "id": "msg-uuid-2",
      "roomId": "room-uuid-123",
      "senderId": "coach-456",
      "timestamp": "2025-12-07T10:36:00",
      "type": "IMAGE",
      "content": null,
      "fileUrl": "http://server/uploads/images/abc123.jpg",
      "fileMetadata": {
        "originalName": "photo.jpg",
        "size": 102400,
        "mimeType": "image/jpeg"
      }
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": {
      "sorted": true,
      "unsorted": false
    }
  },
  "totalElements": 150,
  "totalPages": 8,
  "last": false,
  "first": true,
  "numberOfElements": 20
}
```

**Error Responses:**
- `401 Unauthorized` - Missing or invalid token
- `404 Not Found` - Room not found
- `500 Internal Server Error` - Server error

---

### 2.3. File Upload API

#### 2.2.1. Upload File

Upload file (image, audio, document) lên server.

**Endpoint:** `POST /api/v1/files/upload`

**Authentication:** ❌ Không cần (được permitAll trong SecurityConfig)

**Content-Type:** `multipart/form-data`

**Request:**
- `file` (File, required) - File cần upload

**Supported File Types:**
- **Images:** `image/*` (jpg, png, gif, webp, etc.)
- **Audio:** `audio/*` (mp3, wav, webm, etc.)
- **Documents:** 
  - `application/pdf`
  - `application/msword` (.doc)
  - `application/vnd.openxmlformats-officedocument.wordprocessingml.document` (.docx)
  - `application/vnd.ms-excel` (.xls)
  - `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` (.xlsx)
  - `application/zip`

**Response:** `200 OK`
```json
{
  "fileUrl": "http://server/uploads/images/abc123.jpg",
  "metadata": {
    "originalFileName": "photo.jpg",
    "fileSize": 102400,
    "contentType": "image/jpeg"
  }
}
```

**Error Responses:**
- `400 Bad Request` - File is empty or unsupported type
- `500 Internal Server Error` - Upload failed

**File Storage:**
- Images: `/uploads/images/`
- Audio: `/uploads/audio/`
- Documents: `/uploads/documents/`

---

### 2.4. Internal Tools APIs

#### 2.3.1. Generate Token (Internal)

Tạo JWT token cho một user ID (chỉ dùng cho testing/internal).

**Endpoint:** `GET /internal/api/v1/gentoken/{userId}`

**Authentication:** ❌ Không cần (Internal API)

**Path Parameters:**
- `userId` (String, required) - ID của user

**Example:**
```
GET /internal/api/v1/gentoken/user-123
```

**Response:** `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**⚠️ Lưu ý:** Endpoint này chỉ dùng cho testing. Trong production, nên bảo vệ endpoint này hoặc disable.

---

### 2.5. Test Token API (Dev Only)

#### 2.4.1. Generate Test Token

Tạo JWT token với roles cụ thể (chỉ hoạt động trong môi trường `dev`).

**Endpoint:** `POST /test/generate-token`

**Authentication:** ❌ Không cần

**Profile:** `dev` (chỉ hoạt động khi `spring.profiles.active=dev`)

**Request Body:**
```json
{
  "userId": "user-123",
  "roles": ["ADMIN", "COACH"]
}
```

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Error Responses:**
- `404 Not Found` - Endpoint không tồn tại (nếu không phải dev profile)

---

## 3. WEBSOCKET/STOMP API

### 3.1. WebSocket Connection

**Endpoint:** `ws://localhost:8080/ws` (Development)  
**Endpoint:** `wss://your-api-gateway-url/ws` (Production)

**Protocol:** STOMP over SockJS

**Authentication:** ✅ Required (JWT token trong CONNECT frame)

### 3.2. Chat Message APIs

#### 3.2.1. Send Message

Gửi tin nhắn vào một phòng chat.

**Destination:** `/app/chat.sendMessage/{roomId}`

**Method:** `SEND`

**Authentication:** ✅ Required (từ WebSocket connection)

**Path Variables:**
- `roomId` (String, required) - ID của phòng chat

**Payload:**
```json
{
  "type": "TEXT",
  "content": "Hello, how are you?",
  "fileUrl": null,
  "fileMetadata": null
}
```

**For IMAGE message:**
```json
{
  "type": "IMAGE",
  "content": null,
  "fileUrl": "http://server/uploads/images/abc123.jpg",
  "fileMetadata": {
    "originalFileName": "photo.jpg",
    "fileSize": 102400,
    "contentType": "image/jpeg"
  }
}
```

**Response:** Server sẽ broadcast message đến topic `/topic/room/{roomId}`

**Broadcast Message Format:**
```json
{
  "id": "msg-uuid-123",
  "roomId": "room-uuid-123",
  "senderId": "user-123",
  "timestamp": "2025-12-07T10:35:00",
  "type": "TEXT",
  "content": "Hello, how are you?",
  "fileUrl": null,
  "fileMetadata": null
}
```

**Error Handling:**
- Nếu `principal` (authenticated user) là null, message sẽ bị reject và log error
- Message chỉ được gửi nếu user đã authenticated qua WebSocket

---

#### 3.2.2. Subscribe to Messages

Subscribe để nhận tin nhắn từ một phòng chat.

**Topic:** `/topic/room/{roomId}`

**Method:** `SUBSCRIBE`

**Example:**
```javascript
stompClient.subscribe('/topic/room/room-uuid-123', function(message) {
  const msg = JSON.parse(message.body);
  console.log('Received message:', msg);
});
```

**Message Format:** Giống như broadcast message format ở trên.

---

## 4. DATA MODELS

### 4.1. ChatRoomResponse

```json
{
  "id": "string (UUID)",
  "vipId": "string",
  "coachId": "string",
  "createdAt": "datetime (ISO 8601)"
}
```

### 4.2. MessageResponse

```json
{
  "id": "string (UUID)",
  "roomId": "string (UUID)",
  "senderId": "string",
  "timestamp": "datetime (ISO 8601)",
  "type": "TEXT | IMAGE | VOICE | FILE",
  "content": "string | null",
  "fileUrl": "string | null",
  "fileMetadata": {
    "originalName": "string",
    "size": "number (bytes)",
    "mimeType": "string (MIME type)"
  } | null
}
```

### 4.3. FileUploadResponse

```json
{
  "fileUrl": "string (full URL)",
  "metadata": {
    "originalName": "string",
    "size": "number (bytes)",
    "mimeType": "string (MIME type)"
  }
}
```

### 4.4. SendMessageRequest

```json
{
  "type": "TEXT | IMAGE | VOICE | FILE",
  "content": "string | null",
  "fileUrl": "string | null",
  "fileMetadata": {
    "originalName": "string",
    "size": "number",
    "mimeType": "string"
  } | null
}
```

### 4.5. SignalingMessage

```json
{
  "type": "offer | answer | ice-candidate",
  "payload": "object (SDP or ICE candidate data)"
}
```

### 4.6. MessageType Enum

- `TEXT` - Tin nhắn văn bản
- `IMAGE` - Tin nhắn có hình ảnh
- `VOICE` - Tin nhắn có audio
- `FILE` - Tin nhắn có file đính kèm

---

## 5. ERROR CODES

### 5.1. HTTP Status Codes

| Code | Description | When |
|------|-------------|------|
| `200` | OK | Request thành công |
| `400` | Bad Request | Request body không hợp lệ |
| `401` | Unauthorized | Thiếu hoặc token không hợp lệ |
| `404` | Not Found | Resource không tồn tại |
| `500` | Internal Server Error | Lỗi server |

### 5.2. Error Response Format

```json
{
  "error": "Error message",
  "status": 400,
  "timestamp": "2025-12-07T10:30:00"
}
```

**Lưu ý:** Một số endpoints có thể trả về error message dạng string đơn giản.

---

## 6. SECURITY NOTES

### 7.1. Authentication

- ✅ Tất cả API endpoints (trừ `/internal/**` và `/api/v1/files/upload`) yêu cầu JWT token
- ✅ WebSocket connections yêu cầu JWT token trong CONNECT frame
- ⚠️ Backend chỉ kiểm tra sự tồn tại của header `Authorization`, không validate token (API Gateway đã validate)

### 7.2. Authorization

- ⚠️ Hiện tại chưa có phân quyền theo role ở backend
- ⚠️ Tất cả user đã authenticated có quyền như nhau
- 📝 TODO: Implement role-based authorization (`@PreAuthorize`, `hasRole()`, etc.)

### 7.3. CORS

- CORS được cấu hình cho `http://127.0.0.1:5500` và `http://localhost:5500`
- Credentials được cho phép (`allowCredentials: true`)

---

## 7. RATE LIMITING

Hiện tại chưa có rate limiting. Nên implement rate limiting ở API Gateway level.

---

## 8. VERSIONING

API hiện tại sử dụng version `v1` trong path:
- `/api/v1/**` - Public APIs
- `/internal/api/v1/**` - Internal APIs

---

## 9. SUPPORT

Nếu có vấn đề hoặc câu hỏi, vui lòng liên hệ team phát triển.

---

**Document Version:** 1.0.0  
**Last Updated:** 2025-12-07

