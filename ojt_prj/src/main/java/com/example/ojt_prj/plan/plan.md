# Kế hoạch Triển khai Ứng dụng lên AWS (Kiến trúc NLB + WebSocket)

Tài liệu này hướng dẫn các bước để triển khai ứng dụng Spring Boot (ojt_prj) lên môi trường AWS, sử dụng kiến trúc thủ công với EC2, NLB và API Gateway (WebSocket).

**Kiến trúc mục tiêu:**

*   **API Gateway (WebSocket):** Cổng vào duy nhất cho các kết nối chat thời gian thực.
*   **Network Load Balancer (NLB):** Cầu nối (VPC Link) giữa API Gateway và máy chủ EC2.
*   **EC2 (t2.micro):** Môi trường để chạy ứng dụng Spring Boot (.jar).
*   **MongoDB Atlas:** Cơ sở dữ liệu NoSQL được quản lý, ứng dụng sẽ kết nối trực tiếp tới.

**Lưu ý:** Kiến trúc này đã loại bỏ AWS S3. Chức năng upload file sẽ không có, và các thông tin nhạy cảm (chuỗi kết nối DB, JWT key) sẽ được cấu hình trực tiếp trong tệp `application.properties` của ứng dụng.

---

## Bước 0: Điều kiện tiên quyết

*   **Tài khoản AWS:** Một tài khoản AWS đang hoạt động.
*   **Tài khoản MongoDB Atlas:** Đã tạo một cluster miễn phí (M0) và có chuỗi kết nối.
*   **Mã nguồn ứng dụng:** Đã cập nhật tệp `application.properties` với chuỗi kết nối MongoDB và khóa bí mật JWT thật của bạn.
*   **Tệp JAR ứng dụng:** Đã đóng gói ứng dụng thành một tệp JAR thực thi bằng lệnh `mvn clean package`. Tệp JAR sẽ nằm trong thư mục `target/`.

---

## Bước 1: Khởi chạy và Cấu hình Máy chủ (EC2)

1.  Truy cập dịch vụ **EC2** trong AWS Console, nhấp **Launch instance**.
2.  **AMI:** Chọn `Amazon Linux 2` hoặc `Ubuntu` (đảm bảo có nhãn "Free tier eligible").
3.  **Instance Type:** Chọn `t2.micro` (Free tier eligible).
4.  **Key Pair:** Tạo một key pair mới (ví dụ: `chat-app-key`), tải file `.pem` về máy và cất giữ cẩn thận.
5.  **Network Settings (Rất quan trọng):**
    *   Nhấp **Edit** ở mục Network settings.
    *   **Security Group:** Tạo một security group mới (ví dụ: `ec2-chat-sg`).
    *   **Inbound rules (Quy tắc đầu vào):**
        *   **Quy tắc 1:** Type `SSH`, Port `22`, Source `My IP` (Để chỉ bạn mới có thể SSH vào server).
        *   **Quy tắc 2:** Type `Custom TCP`, Port `8080`, Source `VPC của bạn` (ví dụ: `172.31.0.0/16`). Điều này cho phép NLB truy cập, nhưng chặn Internet.
6.  Nhấp **Launch instance**.

---

## Bước 2: Cài đặt và Triển khai Ứng dụng lên EC2

1.  **Kết nối vào EC2:** Dùng terminal và file `.pem` bạn đã tải:
    ```bash
    ssh -i "chat-app-key.pem" ec2-user@<Public-IP-của-EC2>
    ```
2.  **Cài đặt Java:**
    ```bash
    sudo yum update -y
    sudo yum install java-17-amazon-corretto -y 
    ```
3.  **Tải file JAR lên:**
    *   Mở một terminal khác (trên máy của bạn).
    *   Dùng lệnh `scp` để chép file `.jar` lên server EC2:
    ```bash
    scp -i "chat-app-key.pem" target/ojt_prj-0.0.1-SNAPSHOT.jar ec2-user@<Public-IP-của-EC2>:~
    ```
4.  **Chạy ứng dụng:**
    *   Quay lại terminal SSH (đang kết nối với EC2).
    *   Chạy ứng dụng bằng `nohup` để nó chạy ngầm:
    ```bash
    nohup java -jar ojt_prj-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
    ```
    *   Bạn có thể kiểm tra log bằng lệnh `tail -f app.log`.

---

## Bước 3: Cấu hình Network Load Balancer (NLB)

1.  Truy cập **EC2 Console**, vào mục **Target Groups** (ở thanh bên trái).
2.  **Create Target Group:**
    *   **Target type:** Chọn `Instances`.
    *   **Protocol:** `TCP`, **Port:** `8080`.
    *   Chọn VPC mặc định của bạn.
    *   Nhấp **Next**.
3.  **Register Targets:** Chọn instance EC2 bạn đã tạo ở Bước 1 và nhấp **Include as pending below**.
4.  Nhấp **Create target group**.
5.  **Tạo Load Balancer:**
    *   Vào mục **Load Balancers** (ở thanh bên trái).
    *   Nhấp **Create Load Balancer**.
    *   Chọn **Network Load Balancer** -> **Create**.
    *   **Scheme:** Chọn `Internal` (Nội bộ).
    *   **Listeners:** Chọn Protocol `TCP` và Port `8080`.
    *   **Forward to:** Chọn Target Group bạn vừa tạo.
    *   Nhấp **Create load balancer**.

---

## Bước 4: Thiết lập API Gateway (WebSocket)

1.  Truy cập dịch vụ **API Gateway** trong AWS Console.
2.  Ở thanh bên trái, nhấp vào **VPC Links**.
3.  **Create:**
    *   Chọn `VPC Link for REST APIs` (Nó dùng chung cho cả WebSocket).
    *   **Target NLB:** Chọn Network Load Balancer bạn vừa tạo ở Bước 3.
    *   Nhấp **Create**.
4.  **Tạo API:**
    *   Quay lại trang chính API Gateway, nhấp **Create API**.
    *   Tìm hộp **WebSocket API** và nhấp **Build**.
    *   **API name:** `OjtPrjChatApi`
    *   **Route selection expression:** `$request.body.action` (hoặc để mặc định, tùy logic code của bạn).
    *   Nhấp **Next**.
5.  **Tạo Routes:** Thêm các route bạn cần, ví dụ: `$connect`, `$disconnect`, `$default`. Nhấp **Next**.
6.  **Tạo Integrations:**
    *   Với route `$default` (hoặc route xử lý tin nhắn chính), chọn:
        *   **Integration type:** `VPC Link`.
        *   **VPC Link:** Chọn VPC Link bạn đã tạo.
        *   **Integration URI:** Nhập `http://<DNS-của-NLB>:8080` (Bạn có thể lấy DNS của NLB ở trang EC2 > Load Balancers).
    *   Làm tương tự cho `$connect` và `$disconnect` nếu server của bạn cần xử lý chúng.
7.  Nhấp **Next** và **Create and deploy**.
8.  **Tạo Stage:** Đặt tên (ví dụ: `v1`) và nhấp **Deploy**.

---

## Hoàn tất!

Sau khi triển khai, bạn sẽ nhận được một **WebSocket URL** (có dạng `wss://...`). Đây chính là địa chỉ API chính thức mà các ứng dụng client sẽ sử dụng để kết nối WebSocket.

---

## Ước tính chi phí hàng tháng

Dưới đây là ước tính chi phí cho việc vận hành ứng dụng, giả sử bạn đã sử dụng hết 12 tháng miễn phí của AWS.

**Lưu ý:** Chi phí này bao gồm các dịch vụ cho một kiến trúc nâng cao hơn (sử dụng WebSocket và Network Load Balancer), phù hợp cho các ứng dụng thời gian thực như chat.

### 1. EC2 (t2.micro)

*   **12 tháng đầu:** **$0 / tháng** (Nằm trong gói Free Tier).
*   **Sau 12 tháng:** **~ $9.93 / tháng**.

### 2. S3 và MongoDB Atlas

*   **Chi phí:** **$0 / tháng**.
*   Với quy mô nhỏ và lưu trữ cơ bản, cả hai dịch vụ này đều có gói miễn phí (Free Tier) đủ dùng.

### 3. Amazon API Gateway (WebSocket)

API Gateway tính phí dựa trên số lượng tin nhắn và thời gian kết nối.

*   **Tin nhắn:** Miễn phí 1 triệu tin nhắn đầu tiên (trong 12 tháng đầu). Sau đó, giá tại khu vực Singapore là **$1.15 / 1 triệu tin nhắn**.
*   **Kết nối:** **$0.28 / 1 triệu phút kết nối**.
*   **Thực tế:** Với khoảng 100 người dùng, bạn gần như chắc chắn sẽ không vượt qua ngưỡng miễn phí.
*   **➡️ Chi phí ước tính:** **~ $0 / tháng**.

### 4. Network Load Balancer (NLB) - Chi phí chính 💰

Đây là chi phí chính nếu bạn cần một Load Balancer hiệu năng cao cho các kết nối TCP/WebSocket.

*   **Chi phí theo giờ (Cố định):** $0.0252 mỗi giờ (tại Singapore).
    *   *Tính toán:* `$0.0252/giờ * 730 giờ/tháng =` **$18.40 / tháng**.
*   **Chi phí theo NLCU (Biến động):** Phụ thuộc vào lưu lượng sử dụng, nhưng thường rất thấp.
    *   *Ước tính:* **$1.00 - $2.00 / tháng**.

### Tổng kết chi phí (Sau 12 tháng)

*   **Kiến trúc cơ bản (Không có NLB):** ~ **$10 / tháng**
*   **Kiến trúc nâng cao (Có NLB):** `$9.93 (EC2) + $18.40 (NLB) + $2.00 (NLCU)` ≈ **$30.33 / tháng**
