# 📖 PHÂN TÍCH VÍ DỤ NGHIỆP VỤ - USER STORY: TÈO

## 🎯 TÓM TẮT

Ví dụ này mô tả luồng hoạt động của một user (Tèo) từ đăng ký tài khoản, làm quiz, mua gói VIP, đến sử dụng các tính năng của hệ thống.

---

## 📋 LUỒNG NGHIỆP VỤ CHI TIẾT

### Bước 1: Đăng ký tài khoản
**Actor:** Tèo  
**Action:** Đăng ký tài khoản mới  
**System:** Tạo user account trong hệ thống

**Business Rules:**
- User cần cung cấp thông tin cơ bản (email, password, etc.)
- Account được tạo trong AWS Cognito User Pool
- User được gán role mặc định: `CUSTOMER`

---

### Bước 2: Login
**Actor:** Tèo  
**Action:** Đăng nhập vào hệ thống  
**System:** Xác thực và cấp JWT token

**Business Rules:**
- User đăng nhập qua AWS Cognito
- Hệ thống trả về JWT token với claims:
  - `sub`: User ID
  - `cognito:groups`: Roles của user (ví dụ: `["customer"]`)

---

### Bước 3: Trả lời Baseline Assessment Quiz (Fagerström Test)
**Actor:** Tèo  
**Action:** Làm bài quiz đánh giá mức độ nghiện (10 câu hỏi)  
**System:** Tính điểm và đánh giá mức độ nghiện

**Business Rules:**
- Quiz là **Fagerström Test** với 10 câu hỏi về thói quen hút thuốc
- Mỗi câu hỏi có trọng số khác nhau (0-3 points)
- Tổng điểm: 0-10 điểm
- Phân loại mức độ nghiện:
  - 0-2: Very Low Dependence
  - 3-4: Low Dependence
  - 5-6: Medium Dependence
  - 7-8: High Dependence
  - 9-10: Very High Dependence
- Quiz chỉ làm 1 lần khi onboarding
- Không thể skip hoặc sửa đáp án sau khi submit

**API:** `POST /api/onboarding/baseline`

**Kết quả:** Tèo được **8 điểm** → **High Dependence (Nghiện cao)**

---

### Bước 4: Hệ thống recommend Plan Template
**Actor:** System  
**Action:** Recommend plan template dựa trên baseline score  
**System:** Dựa trên kết quả quiz, hệ thống recommend plan phù hợp

**Business Rules:**
- Hệ thống có 3 plan templates:
  - **PLAN_30_DAYS**: Cho người ít nghiện (baselineScore <= 4)
    - Giảm 20-30% mỗi tuần
    - Phù hợp với: Very Low / Low Dependence
  - **PLAN_45_DAYS**: Cho người nghiện trung bình (baselineScore 5-7)
    - Giảm 15-20% mỗi tuần
    - Phù hợp với: Medium Dependence
  - **PLAN_60_DAYS**: Cho người nghiện nặng (baselineScore >= 8)
    - Giảm 10-15% mỗi tuần
    - Phù hợp với: High / Very High Dependence
- Logic recommend:
  ```java
  if (baselineScore <= 4) {
      recommendedPlan = "PLAN_30_DAYS";
  } else if (baselineScore <= 7) {
      recommendedPlan = "PLAN_45_DAYS";
  } else {
      recommendedPlan = "PLAN_60_DAYS";
  }
  ```

**API Response:**
```json
{
  "baselineScore": 8,
  "addictionLevel": "HIGH",
  "recommendedTemplateId": "uuid-plan-60",
  "recommendationReason": "Mức độ phụ thuộc cao, cần lộ trình giảm dần từ từ..."
}
```

**Kết quả:** Hệ thống recommend **PLAN_60_DAYS** (vì Tèo có 8 điểm - High Dependence)

---

### Bước 5: Tèo tạo Program với Trial
**Actor:** Tèo  
**Action:** Tạo program với trial mode  
**System:** Tạo program và kích hoạt trial period (7 ngày)

**Business Rules:**
- 1 user chỉ có 1 active program tại 1 thời điểm
- Trial mode: Cho phép dùng thử 7 ngày miễn phí
- Khi tạo program:
  1. Tạo Program với status = `ACTIVE`
  2. Generate tất cả steps (daily tasks) cho 60 ngày
  3. Tạo initial streak = 0
  4. Unlock badge **"Khởi Hành"** (PROG_LV1)
  5. Tính `trialEndDate` = today + 7 days

**API:** `POST /v1/programs`

**Request:**
```json
{
  "planTemplateId": "uuid-plan-60",
  "trial": true,
  "coachId": null
}
```

**Response:**
```json
{
  "id": "uuid-program",
  "userId": "uuid-user",
  "planTemplateId": "uuid-plan-60",
  "status": "ACTIVE",
  "startedAt": "2025-12-06",
  "trialEndDate": "2025-12-13",
  "isTrial": true
}
```

**Kết quả:** Tèo có program active với trial 7 ngày, có thể làm daily tasks và chat với coach

---

### Bước 6: Sau 7 ngày trial → Program tự động pause
**Actor:** System  
**Action:** Tự động pause program sau khi trial hết hạn  
**System:** Kiểm tra trial status và pause program nếu chưa upgrade

**Business Rules:**
- Sau khi trial hết hạn:
  - Program tự động chuyển status = `PAUSED`
  - User không thể truy cập daily tasks
  - User không thể chat với coach
  - User không thể tạo chat room mới
  - Streak bị pause (không tính ngày)
- User cần upgrade để tiếp tục sử dụng
- Có thể pause tối đa 14 ngày, sau đó tự động end program

**API:** `GET /api/programs/{id}/trial-status`

**Response (sau khi hết hạn):**
```json
{
  "isTrial": true,
  "trialStartDate": "2025-12-06",
  "trialEndDate": "2025-12-13",
  "daysRemaining": 0,
  "canUpgrade": true,
  "upgradeCTA": "Nâng cấp ngay để tiếp tục"
}
```

**Kết quả:** Program của Tèo bị pause, không thể tham gia các hoạt động

---

### Bước 7: Tèo xin má 500k upgrade program
**Actor:** Tèo  
**Action:** Upgrade program từ trial lên paid với giá 500,000 VNĐ  
**System:** Xử lý thanh toán và resume program

**Business Rules:**
- Payment flow:
  1. User chọn upgrade program
  2. Hệ thống tạo payment order
  3. User thanh toán (qua payment gateway)
  4. Hệ thống xác nhận thanh toán
  5. Resume program (status = `ACTIVE`, `isTrial = false`)
- Sau khi upgrade:
  - Program được resume, tiếp tục từ ngày đã pause
  - User có quyền truy cập đầy đủ tính năng:
    - Daily tasks
    - Quiz
    - Smoke events tracking
    - Streak tracking
  - User có thể chọn coach (nếu chưa có)
  - User có thể tạo chat room với coach

**Kết quả:** Tèo upgrade thành công, program được resume và tiếp tục

---

### Bước 8: Tèo thấy Tèo cô đơn
**Actor:** Tèo  
**Action:** Nhận thấy cảm giác cô đơn trong quá trình cai thuốc  
**System:** (Không có action cụ thể, đây là trạng thái tâm lý của user)

**Business Rules:**
- Đây là một trong những thách thức tâm lý khi cai thuốc
- Hệ thống có thể hỗ trợ qua:
  - Chat với coach (đã có trong program)
  - Tham gia diễn đàn cộng đồng (cần gói Premium)
  - Tìm bạn đồng hành trên diễn đàn
  - Xem progress của người khác (nếu public)

**Lưu ý:** Để truy cập diễn đàn, Tèo cần upgrade lên gói Premium

---

### Bước 9: Tèo xin ba 50k upgrade lên gói Premium
**Actor:** Tèo  
**Action:** Upgrade lên gói Premium với giá 50,000 VNĐ (phần chênh lệch)  
**System:** Xử lý upgrade và unlock tính năng diễn đàn

**Business Rules:**
- Upgrade flow:
  1. User chọn upgrade lên Premium
  2. Hệ thống tính toán số tiền cần trả thêm (dựa trên thời gian còn lại)
  3. User thanh toán phần chênh lệch
  4. Hệ thống unlock tính năng Premium
- Gói Premium cung cấp:
  - Tất cả tính năng của gói cơ bản:
    - Daily tasks
    - Quiz
    - Smoke events tracking
    - Streak tracking
    - Chat với coach
  - **Truy cập diễn đàn cộng đồng:**
    - Tìm bạn đồng hành
    - Chia sẻ progress
    - Tham gia thảo luận
    - Xem leaderboard

**Kết quả:** Tèo upgrade thành công lên Premium, có thể truy cập diễn đàn và tìm bạn đồng hành

---

## 🔄 TỔNG KẾT LUỒNG

```
1. Đăng ký tài khoản
   ↓
2. Login
   ↓
3. Làm Baseline Quiz (Fagerström Test) → 8 điểm → High Dependence
   ↓
4. Hệ thống recommend PLAN_60_DAYS
   ↓
5. Tạo Program với Trial (7 ngày)
   - Generate 60 daily tasks
   - Unlock badge "Khởi Hành"
   - Có thể làm tasks, chat với coach
   ↓
6. Trial hết hạn → Program tự động pause
   ↓
7. Upgrade Program (500k) → Resume program
   - Tiếp tục daily tasks
   - Tiếp tục streak tracking
   - Chat với coach
   ↓
8. Cảm thấy cô đơn → Muốn tìm bạn đồng hành
   ↓
9. Upgrade lên Premium (50k) → Unlock diễn đàn
   - Truy cập diễn đàn cộng đồng
   - Tìm bạn đồng hành
   - Chia sẻ progress
```

---

## 📊 MAPPING VỚI CÁC HỆ THỐNG

### 1. Program Service (Quản lý chương trình cai thuốc)

**Các bước liên quan:**
- **Bước 3:** Baseline Quiz → `POST /api/onboarding/baseline`
- **Bước 4:** Plan Recommendation → Recommend plan template
- **Bước 5:** Create Program → `POST /v1/programs` (với trial: true)
- **Bước 6:** Trial Status → `GET /api/programs/{id}/trial-status`
- **Bước 7:** Upgrade Program → Resume program, tiếp tục daily tasks
- **Bước 9:** Upgrade Premium → Unlock diễn đàn

**Tính năng:**
- Daily tasks (reading, quiz, exercise, reflection)
- Smoke events tracking
- Streak tracking
- Badges & Points system
- Program management (pause, resume, end)

### 2. Chat System (Hệ thống chat với coach)

**Các bước liên quan:**
- **Bước 5:** Sau khi tạo program, Tèo có thể chọn coach
  - Tèo gọi API: `GET /api/v1/coaches/available`
  - Hệ thống hiển thị danh sách coach chưa đủ 3 user
  - Tèo chọn coach và gọi API: `POST /api/v1/chat-rooms`
  - Hệ thống tạo Chat Room giữa Tèo (VIP) và coach
- **Bước 7:** Sau khi upgrade, Tèo tiếp tục chat với coach
- **Bước 8:** Tèo có thể chat với coach về cảm giác cô đơn

**Tính năng:**
- Real-time chat với coach
- File upload (images, audio, documents)
- Message history

### 3. Forum Service (Diễn đàn cộng đồng - Premium)

**Các bước liên quan:**
- **Bước 9:** Sau khi upgrade Premium, Tèo có thể:
  - Truy cập diễn đàn
  - Tìm bạn đồng hành
  - Chia sẻ progress
  - Tham gia thảo luận

**Tính năng:**
- Forum posts & comments
- Find companion
- Share progress
- Leaderboard

---

## 🎯 BUSINESS RULES TỪ VÍ DỤ

### 1. Baseline Assessment Quiz
- **BR-100**: Hệ thống có quiz Fagerström Test (10 câu hỏi) đánh giá mức độ nghiện
- **BR-101**: Điểm quiz: 0-10 điểm, phân loại:
  - 0-2: Very Low Dependence
  - 3-4: Low Dependence
  - 5-6: Medium Dependence
  - 7-8: High Dependence
  - 9-10: Very High Dependence
- **BR-102**: Quiz chỉ làm 1 lần khi onboarding, không thể skip hoặc sửa
- **BR-103**: Hệ thống recommend plan template dựa trên baseline score:
  - <= 4: PLAN_30_DAYS
  - 5-7: PLAN_45_DAYS
  - >= 8: PLAN_60_DAYS

### 2. Program Enrollment
- **BR-104**: 1 user chỉ có 1 active program tại 1 thời điểm
- **BR-105**: User có thể tạo program với trial mode (7 ngày miễn phí)
- **BR-106**: Khi tạo program:
  - Generate tất cả daily tasks cho toàn bộ lộ trình
  - Unlock badge "Khởi Hành" (PROG_LV1)
  - Tạo initial streak = 0
  - Set trialEndDate = today + 7 days

### 3. Trial Period
- **BR-107**: Trial period: 7 ngày miễn phí
- **BR-108**: Trong thời gian trial, user có quyền truy cập đầy đủ:
  - Daily tasks
  - Quiz
  - Smoke events tracking
  - Streak tracking
  - Chat với coach
- **BR-109**: Sau khi trial hết hạn, program tự động pause
- **BR-110**: Program có thể pause tối đa 14 ngày, sau đó tự động end

### 4. Payment & Subscription
- **BR-111**: User cần upgrade để tiếp tục sử dụng sau trial
- **BR-112**: Hệ thống hỗ trợ upgrade (trả phần chênh lệch)
- **BR-113**: Sau khi upgrade, program được resume và tiếp tục từ ngày đã pause

### 5. Premium Features
- **BR-114**: Gói Premium cung cấp:
  - Tất cả tính năng cơ bản
  - Truy cập diễn đàn cộng đồng
  - Tìm bạn đồng hành
  - Chia sẻ progress
  - Leaderboard

### 6. Access Control
- **BR-115**: User chỉ có thể chọn coach sau khi có program active (trial hoặc paid)
- **BR-116**: User chỉ có thể truy cập diễn đàn với gói Premium
- **BR-117**: User không thể tạo chat room nếu program không active

---

## 🔗 INTEGRATION POINTS

### 1. Program Service
- Quản lý program enrollment
- Daily tasks management
- Quiz engine
- Smoke events tracking
- Streak calculation
- Badges & Points system
- Program lifecycle (pause, resume, end)

### 2. Payment Service
- Xử lý thanh toán upgrade program
- Xử lý upgrade Premium
- Quản lý subscription status

### 3. Chat System (Current System - ojt_prj)
- Chọn coach (sau khi có program active)
- Tạo chat room
- Real-time chat với coach
- File upload

### 4. Forum Service (Premium Feature)
- Diễn đàn cộng đồng
- Tìm bạn đồng hành
- Chia sẻ progress
- Leaderboard

### 5. Notification Service
- Daily reminders
- Streak alerts
- Trial expiring notifications
- Encouragement messages

---

## 📝 NOTES

- Ví dụ này mô tả một hệ thống lớn hơn (có quiz, payment, subscription)
- Chat system hiện tại chỉ là một phần của hệ thống lớn
- Cần tích hợp với các service khác để hoàn thiện user flow
- Payment và Subscription management có thể là external services

---

**Document Version:** 1.0.0  
**Last Updated:** 2025-12-07

