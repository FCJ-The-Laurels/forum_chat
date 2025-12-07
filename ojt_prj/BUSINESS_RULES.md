# TÓM TẮT HẠ TẦNG AWS

**Account ID:** 140570829989  
**User:** AdminUser  
**Primary Region:** ap-southeast-1 (Singapore)  
**Secondary Region:** us-east-1 (N. Virginia) - Cognito & S3 Static Website  
**Ngày kiểm tra:** 2025-12-06

---

## 1. COMPUTE SERVICES

### 1.1. EC2 Instances
- **Trạng thái:** Đang kiểm tra...
- **Note:** Sử dụng lệnh `aws ec2 describe-instances` để xem chi tiết

### 1.2. Lambda Functions
Có **6 Lambda Functions** đang hoạt động:

| Function Name | Runtime | Memory (MB) | Timeout (s) | Mô tả |
|--------------|---------|------------|-------------|-------|
| AdminManageCoachesFunction | nodejs20.x | 512 | 30 | Quản lý coaches (Cognito) |
| PaymentFunction | nodejs24.x | 128 | 3 | Xử lý thanh toán |
| MoMoIPNHandlerFunction | nodejs20.x | 256 | 15 | Xử lý IPN từ MoMo |
| leaflungs-websocket-authorizer | nodejs20.x | 256 | 30 | WebSocket authorizer |
| MoMoPaymentCreationFunction | nodejs20.x | 256 | 30 | Tạo thanh toán MoMo |
| image-upload-lambda | nodejs20.x | 256 | 10 | Upload ảnh lên S3 |

---

## 2. DATABASE SERVICES

### 2.1. RDS (Relational Database Service)
- **Trạng thái:** Đang kiểm tra...
- **Note:** Sử dụng lệnh `aws rds describe-db-instances` để xem chi tiết

### 2.2. DynamoDB
- **Số lượng tables:** 0
- **Trạng thái:** Không có DynamoDB tables

---

## 3. STORAGE SERVICES

### 3.1. S3 Buckets
Có **3 S3 Buckets**:

| Bucket Name | Region | Ngày tạo | Mục đích | Static Website |
|------------|--------|----------|----------|----------------|
| leaflungs-frontend-new | ap-southeast-1 | 2025-11-24 | Frontend React app | ✅ Enabled (index.html) |
| leaflungs-images | ap-southeast-1 | 2025-11-30 | Lưu trữ hình ảnh | ❌ Disabled |
| leaflungs-images-sg | ap-southeast-1 | 2025-12-01 | Lưu trữ hình ảnh (Singapore) | ❌ Disabled |

**S3 Static Website Configuration:**
- **Bucket:** leaflungs-frontend-new
- **Index Document:** index.html
- **Error Document:** index.html (SPA routing support)
- **Region:** ap-southeast-1
- **Note:** Có thể có bucket tương tự ở us-east-1 cho static website hosting

---

## 4. NETWORKING SERVICES

### 4.1. VPC (Virtual Private Cloud)
- **VPC ID:** vpc-046dc916dde2fb93f
- **CIDR Block:** 172.0.0.0/18
- **Name:** project-bundau-milo

### 4.2. Load Balancers
- **Network Load Balancer:** leaflungs-userinfo-nlb
  - **DNS:** leaflungs-userinfo-nlb-3c1d58c7a3d41477.elb.ap-southeast-1.amazonaws.com
  - **Type:** Network Load Balancer
  - **Status:** Active

### 4.3. CloudFront Distributions
- **Distribution ID:** E1NREZDKTJH6Y9
- **Domain:** d2yo2hr161ib8h.cloudfront.net
- **Status:** Deployed
- **Origin:** S3 bucket `leaflungs-frontend-new`
- **Mục đích:** CDN cho React frontend app

---

## 5. API SERVICES

### 5.1. API Gateway (REST APIs)
Có **2 REST APIs**:

| API Name | API ID | Ngày tạo | Mô tả |
|----------|--------|----------|-------|
| LeafLungs-UserInfo-API | v7agf76rrh | 2025-11-24 | API Gateway cho User Info Service |
| leaflungs-chat-api | vuds39de1b | 2025-12-02 | Chat service REST API với Cognito authorization |

---

## 6. SECURITY & IDENTITY

### 6.1. Amazon Cognito (us-east-1)
**User Pool:**
- **Name:** leaflungs-user-pool
- **User Pool ID:** us-east-1_dskUsnKt3
- **Region:** us-east-1 (N. Virginia)
- **Status:** Active
- **Created:** 2025-11-24
- **Tags:**
  - Environment: production
  - Project: smoking-cessation-platform

**User Pool Clients:**
- **Client ID:** 4175kqc33olfjinhkll4jme379
- **Client Name:** leaflungs-web-client

**Lambda Triggers:**
- **Post Confirmation:** CognitoPostConfirmationLambdaRole
- **Admin Operations:** AdminManageCoachesFunction (sử dụng Cognito)

**Note:** Cognito được đặt ở us-east-1 để tận dụng tính năng global của Cognito và giảm latency.

### 6.2. IAM Users
- **Số lượng:** Đang kiểm tra...
- **Current User:** AdminUser (AIDASBOVMUSSXGX73IO5W)

### 6.3. IAM Roles
- **Số lượng:** Nhiều roles (bao gồm service-linked roles và custom roles)
- **Custom Roles chính:**
  - AdminOperationsLambdaRole
  - ImageUploadLambdaRole
  - LambdaMoMoExecutionRole
  - leaflungs-websocket-authorizer-role
  - CognitoPostConfirmationLambdaRole
  - rds-monitoring-role

---

## 7. MONITORING & LOGGING

### 7.1. CloudWatch Log Groups
Có **5 Log Groups**:

| Log Group Name | Mục đích |
|----------------|----------|
| /aws/lambda/AdminManageCoachesFunction | Logs cho Lambda quản lý coaches |
| /aws/lambda/MoMoIPNHandlerFunction | Logs cho Lambda xử lý IPN MoMo |
| /aws/lambda/MoMoPaymentCreationFunction | Logs cho Lambda tạo thanh toán MoMo |
| /aws/lambda/image-upload-lambda | Logs cho Lambda upload ảnh |
| /aws/vpc/flowlogs | VPC Flow Logs |

---

## 8. AUTHENTICATION & AUTHORIZATION

### 8.1. Amazon Cognito User Pool (us-east-1)
- **User Pool ID:** us-east-1_dskUsnKt3
- **Name:** leaflungs-user-pool
- **Region:** us-east-1
- **Client ID:** 4175kqc33olfjinhkll4jme379
- **Client Name:** leaflungs-web-client
- **Lambda Triggers:** Post Confirmation
- **Integration:** 
  - Frontend React app (qua CloudFront)
  - AdminManageCoachesFunction
  - leaflungs-chat-api (API Gateway)

---

## 9. CÁC SERVICES KHÁC

### 9.1. Route53
- **Hosted Zones:** Đang kiểm tra...

### 9.2. SNS (Simple Notification Service)
- **Topics:** Đang kiểm tra...

### 9.3. SQS (Simple Queue Service)
- **Queues:** Đang kiểm tra...

### 9.4. ElastiCache
- **Clusters:** 0

### 9.5. ECS/EKS
- **ECS Clusters:** 0
- **EKS Clusters:** 0

### 9.6. Secrets Manager
- **Secrets:** 0

### 9.7. Systems Manager
- **Parameters:** 0

### 9.8. CloudFormation
- **Stacks:** Không có hoặc không có quyền truy cập

---

## 10. KIẾN TRÚC TỔNG QUAN

### 10.0. Multi-Region Architecture
```
Primary Region (ap-southeast-1):
  - Compute: Lambda, EC2, RDS
  - Storage: S3 Buckets
  - Networking: VPC, Load Balancers
  - APIs: API Gateway, CloudFront

Secondary Region (us-east-1):
  - Authentication: Cognito User Pool
  - S3 Static Website: (có thể có bucket backup)
  
Lý do sử dụng us-east-1 cho Cognito:
  - Global service với latency thấp
  - Tính năng mới nhất thường có sẵn ở us-east-1 trước
  - Tương thích tốt với các services khác
```

### 10.1. Frontend
```
CloudFront (CDN) - ap-southeast-1
  └─> S3 Bucket Static Website (leaflungs-frontend-new) - ap-southeast-1
      └─> React Application
          └─> Cognito Authentication (us-east-1)
              └─> User Pool: leaflungs-user-pool
                  └─> Client: leaflungs-web-client
```

### 10.2. Backend APIs
```
API Gateway (LeafLungs-UserInfo-API)
  └─> Network Load Balancer (leaflungs-userinfo-nlb)
      └─> Backend Services

API Gateway (leaflungs-chat-api)
  └─> Chat Service với Cognito Auth
```

### 10.3. Lambda Functions
```
- AdminManageCoachesFunction → Cognito User Pool (us-east-1_dskUsnKt3)
- PaymentFunction → Payment Processing
- MoMoPaymentCreationFunction → MoMo Payment Gateway
- MoMoIPNHandlerFunction → MoMo IPN Handler
- image-upload-lambda → S3 (leaflungs-images-sg)
- leaflungs-websocket-authorizer → WebSocket Auth
- CognitoPostConfirmationLambda → Cognito Post Confirmation Trigger
```

### 10.4. Storage
```
S3 Buckets:
  - leaflungs-frontend-new (Frontend static files)
  - leaflungs-images (Image storage)
  - leaflungs-images-sg (Image storage Singapore)
```

---

## 11. COST OPTIMIZATION NOTES

1. **Lambda Functions:** 6 functions đang chạy, cần review memory allocation
2. **RDS:** Cần kiểm tra instance size và backup retention
3. **S3:** 3 buckets, cần review lifecycle policies
4. **CloudFront:** 1 distribution đang active
5. **Load Balancer:** 1 NLB đang chạy

---

## 12. SECURITY NOTES

1. **IAM:** Sử dụng AdminUser với quyền cao, nên tạo IAM roles riêng cho từng service
2. **VPC:** Có 1 VPC với CIDR 172.0.0.0/18
3. **Security Groups:** Cần review security groups cho EC2 và RDS
4. **Encryption:** RDS snapshots đã được encrypt với KMS key
5. **Cognito:** User Pool ở us-east-1, đảm bảo CORS và domain configuration đúng
6. **S3 Static Website:** Đã cấu hình index.html và error document cho SPA routing

---

## 13. LỆNH HỮU ÍCH ĐỂ KIỂM TRA CHI TIẾT

```bash
# EC2 Instances
aws ec2 describe-instances --query "Reservations[*].Instances[*].[InstanceId,InstanceType,State.Name,Tags[?Key=='Name'].Value|[0]]" --output table

# RDS Databases
aws rds describe-db-instances --query "DBInstances[*].[DBInstanceIdentifier,Engine,DBInstanceStatus,Endpoint.Address]" --output table

# Security Groups
aws ec2 describe-security-groups --query "SecurityGroups[*].[GroupId,GroupName,Description]" --output table

# S3 Bucket Details
aws s3 ls --recursive leaflungs-frontend-new
aws s3 ls --recursive leaflungs-images
aws s3 ls --recursive leaflungs-images-sg

# Lambda Function Details
aws lambda get-function --function-name AdminManageCoachesFunction

# API Gateway Details
aws apigateway get-rest-api --rest-api-id v7agf76rrh
aws apigateway get-rest-api --rest-api-id vuds39de1b

# CloudFront Details
aws cloudfront get-distribution --id E1NREZDKTJH6Y9

# VPC Details
aws ec2 describe-vpcs --vpc-ids vpc-046dc916dde2fb93f
aws ec2 describe-subnets --filters "Name=vpc-id,Values=vpc-046dc916dde2fb93f"

# Cognito User Pool Details (us-east-1)
aws cognito-idp describe-user-pool --user-pool-id us-east-1_dskUsnKt3 --region us-east-1
aws cognito-idp list-user-pool-clients --user-pool-id us-east-1_dskUsnKt3 --region us-east-1

# S3 Static Website Configuration
aws s3api get-bucket-website --bucket leaflungs-frontend-new
aws s3api get-bucket-location --bucket leaflungs-frontend-new
```

---

## 14. SCRIPT TỰ ĐỘNG HÓA

Đã tạo 2 scripts để tự động list tất cả resources:
- `list_aws_resources.sh` - Bash script (cho Linux/Mac)
- `list_aws_resources.ps1` - PowerShell script (cho Windows)

Chạy script:
```bash
# Linux/Mac
bash ojt_prj/list_aws_resources.sh

# Windows
powershell -ExecutionPolicy Bypass -File ojt_prj\list_aws_resources.ps1
```

---

**Lưu ý:** Tài liệu này được tạo tự động từ AWS CLI. Một số thông tin có thể cần được cập nhật thủ công hoặc chạy lại script để có dữ liệu mới nhất.


# BUSINESS RULES - HỆ THỐNG CHAT

## 1. QUẢN LÝ VIP PACKAGE & COACH SELECTION

### 1.1. Quiz & Assessment
- **BR-001**: Hệ thống có quiz đánh giá mức độ nghiện
- **BR-002**: Điểm quiz quyết định mức độ nghiện:
  - 0-20 điểm: Không nghiện
  - 21-40 điểm: Nghiện nhẹ
  - 41-60 điểm: Nghiện trung bình
  - 61+ điểm: Nghiện nặng
- **BR-003**: Hệ thống recommend gói VIP dựa trên mức độ nghiện từ quiz

### 1.2. Trial Period
- **BR-004**: User có thể dùng trial 7 ngày miễn phí trước khi mua gói
- **BR-005**: Trong thời gian trial, user có quyền truy cập đầy đủ tính năng của gói
- **BR-006**: Sau khi trial hết hạn, user không thể sử dụng tính năng premium (không thể chọn coach, không thể tạo chat room)
- **BR-007**: User cần mua gói để tiếp tục sử dụng sau trial

### 1.3. Mua Gói VIP
- **BR-008**: User phải mua gói VIP trước khi có thể chọn coach (sau khi trial hết hạn)
- **BR-009**: Sau khi mua gói VIP thành công, user mới có quyền chọn coach
- **BR-010**: VIP package được quản lý bởi hệ thống payment (external service)
- **BR-011**: Hệ thống hỗ trợ 3 gói VIP:
  - **L1: Thức Tỉnh** (UUID: `11111111-1111-1111-1111-111111111111`): 30 ngày, phù hợp nghiện nhẹ
  - **L2: Lộ trình**: 60 ngày, phù hợp nghiện trung bình
  - **L3: Premium**: 90 ngày, phù hợp nghiện nặng, có thêm tính năng diễn đàn cộng đồng
- **BR-012**: Hệ thống hỗ trợ upgrade gói (user trả phần chênh lệch)

### 1.4. Chọn Coach
- **BR-013**: Sau khi mua gói VIP (hoặc trong trial), user có thể chọn coach từ danh sách available coaches
- **BR-014**: Một coach tối đa được gán cho 3 user (VIP)
- **BR-015**: Coach nào đã đủ 3 user thì **KHÔNG** hiển thị trong danh sách available coaches
- **BR-016**: Coach nào chưa đủ 3 user (ví dụ: 0/3, 1/3, 2/3) thì **HIỂN THỊ** trong danh sách available coaches
- **BR-017**: Khi user chọn coach, hệ thống sẽ tạo Chat Room tự động giữa user (VIP) và coach đã chọn

### 1.5. Available Coaches API
- **BR-018**: API lấy danh sách available coaches chỉ hiển thị các coach chưa đủ 3 user
- **BR-019**: Response bao gồm thông tin coach và số lượng user hiện tại (ví dụ: 2/3)
- **BR-020**: API yêu cầu xác thực JWT (`/api/v1/coaches/available`)
- **BR-021**: User chỉ có thể gọi API này nếu có gói VIP hợp lệ hoặc đang trong trial period

---

## 2. QUẢN LÝ CHAT ROOM (PHÒNG CHAT)

### 2.1. Tạo Chat Room
- **BR-022**: Một Chat Room chỉ được tạo giữa 2 người: VIP (vipId) và Coach (coachId)
- **BR-023**: Chat Room được tạo tự động khi user chọn coach (sau khi mua gói VIP hoặc trong trial)
- **BR-024**: Chat Room ID được tự động tạo bằng UUID dạng String
- **BR-025**: Chat Room được lưu trữ trong MongoDB collection `chat_rooms`
- **BR-026**: Thời gian tạo (createdAt) được tự động gán khi tạo Chat Room
- **BR-027**: API tạo Chat Room có thể được gọi từ:
  - Internal service (`/internal/api/v1/chat-rooms`)
  - Public API với vipId từ JWT token (`/api/v1/chat-rooms`)
- **BR-028**: User chỉ có thể tạo Chat Room nếu có gói VIP hợp lệ hoặc đang trong trial period

### 2.2. Truy vấn Chat Room
- **BR-029**: Người dùng chỉ có thể xem danh sách Chat Room mà họ tham gia (là VIP hoặc Coach)
- **BR-030**: API lấy danh sách Chat Room yêu cầu xác thực JWT (`/api/v1/chat-rooms/me`)

### 2.3. Xác thực quyền truy cập
- **BR-031**: Khi lấy lịch sử tin nhắn, hệ thống cần kiểm tra người dùng có phải là thành viên của Chat Room (TODO: chưa implement)
- **BR-032**: Khi tạo Chat Room, hệ thống cần kiểm tra coach chưa đủ 3 user (TODO: cần validate)
- **BR-033**: User chỉ có thể truy cập Chat Room nếu có gói VIP hợp lệ (không phải trial đã hết hạn)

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

### 12.1. Validation
- **TODO-001**: Validate người dùng là thành viên của Chat Room khi lấy lịch sử tin nhắn
- **TODO-002**: Validate `vipId` và `coachId` khác nhau khi tạo Chat Room
- **TODO-003**: Validate `senderId` là thành viên của `roomId` khi gửi tin nhắn
- **TODO-004**: Validate coach chưa đủ 3 user trước khi tạo Chat Room
- **TODO-005**: Implement API lấy danh sách available coaches (chưa đủ 3 user)

### 12.2. Error Handling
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

