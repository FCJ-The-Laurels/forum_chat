# 🏗️ SYSTEM ARCHITECTURE - TOÀN BỘ HỆ THỐNG

## 📋 TỔNG QUAN

Hệ thống **Smoking Cessation Platform** là một nền tảng hỗ trợ cai thuốc lá với nhiều microservices tích hợp:

1. **Program Service** - Quản lý chương trình cai thuốc
2. **Chat Service (ojt_prj)** - Chat real-time với coach
3. **Forum Service** - Diễn đàn cộng đồng (Premium)
4. **Payment Service** - Xử lý thanh toán
5. **Notification Service** - Gửi thông báo

---

## 🎯 CÁC MICROSERVICES

### 1. Program Service

**Chức năng:**
- Onboarding & Baseline Assessment
- Program Enrollment
- Daily Tasks Management
- Quiz Engine
- Smoke Events Tracking
- Streak Calculation
- Badges & Points System
- Program Lifecycle Management

**APIs chính:**
- `POST /api/onboarding/baseline` - Submit baseline quiz
- `POST /v1/programs` - Create program
- `GET /api/me` - Unified dashboard
- `GET /api/programs/{id}/steps/today` - Get today's tasks
- `PUT /api/programs/{id}/steps/{stepId}/status` - Update task status
- `POST /api/programs/{id}/smoke-events` - Report smoke event
- `GET /api/programs/{id}/streak` - Get current streak

**Database:**
- `programs` - Thông tin chương trình
- `program_steps` - Daily tasks
- `smoke_events` - Lịch sử hút thuốc
- `quiz_attempts` - Kết quả quiz
- `badges` - Huy hiệu đã unlock

---

### 2. Chat Service (ojt_prj)

**Chức năng:**
- Real-time chat với coach
- File upload (images, audio, documents)
- Message history
- Coach selection

**APIs chính:**
- `GET /api/v1/coaches/available` - Get available coaches
- `POST /api/v1/chat-rooms` - Create chat room
- `GET /api/v1/chat-rooms/me` - Get my chat rooms
- `GET /api/v1/chat-rooms/{roomId}/messages` - Get message history
- `POST /api/v1/files/upload` - Upload file

**WebSocket:**
- `/ws` - WebSocket endpoint
- `/app/chat.sendMessage/{roomId}` - Send message
- `/topic/room/{roomId}` - Subscribe to messages

**Database:**
- `chat_rooms` - Phòng chat
- `messages` - Tin nhắn

**Business Rules:**
- 1 coach tối đa 3 user (VIP)
- User chỉ có thể chọn coach khi có program active
- Chat room được tạo tự động khi user chọn coach

---

### 3. Forum Service (Premium)

**Chức năng:**
- Diễn đàn cộng đồng
- Tìm bạn đồng hành
- Chia sẻ progress
- Leaderboard

**Access Control:**
- Chỉ user có gói Premium mới truy cập được

---

### 4. Payment Service

**Chức năng:**
- Xử lý thanh toán
- Quản lý subscription
- Upgrade program
- Upgrade Premium

**Integration:**
- Tích hợp với payment gateway
- Webhook để update subscription status

---

### 5. Notification Service

**Chức năng:**
- Daily reminders
- Streak alerts
- Trial expiring notifications
- Encouragement messages

**Channels:**
- Push notifications
- Email
- In-app notifications

---

## 🔄 USER FLOW TỔNG QUAN

```
1. User đăng ký & Login (Cognito)
   ↓
2. Onboarding:
   - Làm Baseline Quiz (Fagerström Test)
   - Nhận plan recommendation
   ↓
3. Create Program:
   - Chọn plan template
   - Tạo program với trial (7 ngày)
   - Generate daily tasks
   ↓
4. Trong Trial:
   - Làm daily tasks
   - Làm quiz
   - Report smoke events
   - Track streak
   - Chọn coach → Chat với coach
   ↓
5. Trial hết hạn:
   - Program tự động pause
   - Không thể sử dụng tính năng
   ↓
6. Upgrade Program:
   - Thanh toán
   - Resume program
   - Tiếp tục từ ngày đã pause
   ↓
7. Upgrade Premium (Optional):
   - Unlock diễn đàn
   - Tìm bạn đồng hành
   - Chia sẻ progress
```

---

## 🔐 AUTHENTICATION & AUTHORIZATION

### Authentication
- **AWS Cognito** - User authentication
- **JWT Token** - API authentication
- **API Gateway** - Validate token trước khi forward

### Authorization
- **Roles:**
  - `CUSTOMER` - Người dùng thường
  - `COACH` - Huấn luyện viên
  - `ADMIN` - Quản trị viên

- **Access Control:**
  - User chỉ có thể tạo program cho chính mình
  - User chỉ có thể chọn coach khi có program active
  - User chỉ có thể truy cập diễn đàn với Premium
  - Coach chỉ có thể xem progress của customers được assign

---

## 📊 DATA FLOW

### 1. Onboarding Flow
```
User → Cognito (Login) → Program Service (Quiz) → Recommend Plan
```

### 2. Program Creation Flow
```
User → Program Service (Create Program) → Generate Tasks → Unlock Badge
```

### 3. Chat Flow
```
User → Chat Service (Get Available Coaches) → Select Coach → Create Chat Room → WebSocket Chat
```

### 4. Payment Flow
```
User → Payment Service (Upgrade) → Webhook → Program Service (Resume Program)
```

---

## 🗄️ DATABASE ARCHITECTURE

### Program Service Database
- `programs` - Chương trình của user
- `program_steps` - Daily tasks
- `smoke_events` - Lịch sử hút thuốc
- `quiz_attempts` - Kết quả quiz
- `badges` - Huy hiệu
- `user_points` - Điểm của user

### Chat Service Database
- `chat_rooms` - Phòng chat
- `messages` - Tin nhắn

### Shared
- `users` - Thông tin user (Cognito + metadata)
- `coaches` - Thông tin coach

---

## 🔗 SERVICE INTEGRATION

### 1. Program Service ↔ Chat Service
- **Trigger:** User chọn coach
- **Action:** Chat Service tạo chat room
- **Data:** User ID, Coach ID, Program ID

### 2. Payment Service ↔ Program Service
- **Trigger:** Payment success
- **Action:** Program Service resume program
- **Data:** User ID, Program ID, Subscription status

### 3. Program Service ↔ Notification Service
- **Trigger:** Events (streak, trial expiring, etc.)
- **Action:** Send notification
- **Data:** User ID, Event type, Message

---

## 🚀 DEPLOYMENT ARCHITECTURE

### AWS Infrastructure
```
Internet
  ↓
API Gateway (Cognito Authorizer)
  ↓
Network Load Balancer
  ↓
EC2 Instances:
  - Program Service (Port 8081)
  - Chat Service (Port 8080)
  - Forum Service (Port 8082)
  ↓
MongoDB (EC2 hoặc Atlas)
```

### Services
- **Program Service:** Spring Boot application
- **Chat Service (ojt_prj):** Spring Boot + WebSocket
- **Forum Service:** Spring Boot application
- **Payment Service:** Lambda functions hoặc external service
- **Notification Service:** SNS/SES hoặc Lambda

---

## 📝 BUSINESS RULES TỔNG HỢP

### Program Service
- 1 user chỉ có 1 active program
- Trial 7 ngày, sau đó auto pause
- Program có thể pause tối đa 14 ngày
- Daily tasks được gen sẵn khi tạo program

### Chat Service
- 1 coach tối đa 3 user
- User chỉ chọn coach khi có program active
- Chat room tạo tự động khi chọn coach

### Access Control
- Trial: Full access (tasks, chat, quiz)
- Paid: Full access + tiếp tục program
- Premium: Full access + diễn đàn

---

## 🔄 SYNC & CONSISTENCY

### Data Consistency
- User subscription status được sync giữa Payment Service và Program Service
- Program status được check trước khi cho phép chat
- Coach availability được check real-time

### Event-Driven Updates
- Payment success → Resume program
- Trial expired → Pause program
- Program ended → Disable chat access

---

**Document Version:** 1.0.0  
**Last Updated:** 2025-12-07

