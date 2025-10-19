# Kế hoạch triển khai ứng dụng lên AWS (Kiến trúc đơn giản)

Tài liệu này hướng dẫn các bước để triển khai ứng dụng Spring Boot (`ojt_prj`) lên môi trường AWS, chỉ sử dụng các dịch vụ cốt lõi đã chọn.

**Kiến trúc mục tiêu:**

*   **API Gateway:** Cổng vào duy nhất cho mọi yêu cầu từ client.
*   **EC2 (thông qua AWS Elastic Beanstalk):** Môi trường để chạy ứng dụng Spring Boot. Elastic Beanstalk sẽ tự động quản lý các máy chủ EC2.
*   **MongoDB Atlas:** Cơ sở dữ liệu NoSQL được quản lý, ứng dụng sẽ kết nối trực tiếp tới.

**Lưu ý:** Kiến trúc này đã loại bỏ AWS S3 và AWS Parameter Store. Chức năng upload file sẽ không có, và các thông tin nhạy cảm sẽ được cấu hình trực tiếp trong tệp `application.properties` của ứng dụng.

---

## Bước 0: Điều kiện tiên quyết

1.  **Tài khoản AWS:** Một tài khoản AWS đang hoạt động.
2.  **Tài khoản MongoDB Atlas:** Đã tạo một cluster miễn phí (M0) và có chuỗi kết nối.
3.  **Mã nguồn ứng dụng:** Đã cập nhật tệp `application.properties` với chuỗi kết nối MongoDB và khóa bí mật JWT thật của bạn.
4.  **Tệp JAR ứng dụng:** Đã đóng gói ứng dụng thành một tệp JAR thực thi bằng lệnh `mvn clean package`. Tệp JAR sẽ nằm trong thư mục `target/`.

---

## Bước 1: Triển khai ứng dụng với AWS Elastic Beanstalk (EB)

1.  Truy cập dịch vụ **Elastic Beanstalk** trong AWS Console.
2.  Nhấp **Create Application**.
    *   **Application name:** `ojt-prj-app`
3.  Trong trang ứng dụng vừa tạo, nhấp **Create new environment**.
4.  **Environment tier:** Chọn `Web server environment`.
5.  **Platform:**
    *   **Platform:** Chọn `Java`.
    *   **Platform branch:** Chọn một phiên bản tương ứng với Java của bạn (ví dụ: `Corretto 17 running on 64bit Amazon Linux 2`).
6.  **Application code:**
    *   Chọn `Upload your code`.
    *   Nhấp **Choose file** và tải lên tệp `ojt_prj-0.0.1-SNAPSHOT.jar` đã được đóng gói.
7.  Nhấp vào nút **Configure more options**.

### Cấu hình chi tiết cho Môi trường EB

*   **Mục Software:**
    1.  Cuộn đến mục `Software` và nhấp **Edit**.
    2.  Trong phần `Environment properties`, thêm một thuộc tính mới:
        *   **Property name:** `SERVER_PORT`
        *   **Property value:** `8080`
    3.  Nhấp **Save**.

*   **Khởi chạy:**
    1.  Sau khi đã cấu hình xong, cuộn xuống cuối trang và nhấp **Create environment**.
    2.  Quá trình này sẽ mất khoảng 5-10 phút.
    3.  Khi môi trường chuyển sang trạng thái **Health: Ok** (màu xanh lá), hãy sao chép lại **URL** của môi trường được hiển thị ở đầu trang.

---

## Bước 2: Thiết lập API Gateway

1.  Truy cập dịch vụ **API Gateway** trong AWS Console.
2.  Tìm hộp `REST API` và nhấp **Build**.
3.  **Create new API:** Chọn `New API`.
4.  **Settings:**
    *   **API name:** `OjtPrjApi`
    *   **Endpoint Type:** `Regional`
    *   Nhấp **Create API**.
5.  **Tạo Proxy Resource:**
    *   Trong menu `Actions`, chọn `Create Resource`.
    *   Đánh dấu chọn vào ô `Configure as proxy resource`.
    *   Nhấp **Create Resource**.
6.  **Cấu hình Integration Point:**
    *   **Integration type:** `HTTP`.
    *   Đánh dấu chọn `Use HTTP Proxy integration`.
    *   **Endpoint URL:** Dán URL của môi trường Elastic Beanstalk bạn đã sao chép ở bước trước. Thêm `{proxy}` vào cuối.
        *   Ví dụ: `http://ojt-prj-app-env.eba-example.us-east-1.elasticbeanstalk.com/{proxy}`
    *   Nhấp **Save**.
7.  **Triển khai API:**
    *   Trong menu `Actions`, chọn `Deploy API`.
    *   **Deployment stage:** Chọn `[New Stage]`.
    *   **Stage name:** `v1`
    *   Nhấp **Deploy**.

---

## Hoàn tất!

Sau khi triển khai, bạn sẽ nhận được một **Invoke URL**. Đây chính là địa chỉ API chính thức mà các ứng dụng client sẽ sử dụng để giao tiếp với hệ thống của bạn.
