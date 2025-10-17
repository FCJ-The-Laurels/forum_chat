# Kế hoạch triển khai ứng dụng lên AWS

Tài liệu này hướng dẫn chi tiết các bước để triển khai ứng dụng Spring Boot (`ojt_prj`) lên môi trường AWS, sử dụng các dịch vụ được quản lý để thay thế cho các thành phần tự host (như Eureka Server).

**Kiến trúc mục tiêu:**
*   **API Gateway:** Cổng vào duy nhất cho mọi yêu cầu từ client.
*   **Elastic Beanstalk:** Môi trường để chạy ứng dụng Spring Boot.
*   **S3 (Simple Storage Service):** Lưu trữ các tệp được tải lên (ảnh, video,...).
*   **Systems Manager Parameter Store:** Lưu trữ và quản lý các thông tin nhạy cảm (chuỗi kết nối DB, khóa bí mật).
*   **MongoDB Atlas:** Cơ sở dữ liệu NoSQL được quản lý (chạy bên ngoài AWS nhưng được ứng dụng kết nối tới).

---

## Bước 0: Điều kiện tiên quyết

Trước khi bắt đầu, hãy đảm bảo bạn đã chuẩn bị sẵn sàng:

1.  **Tài khoản AWS:** Một tài khoản AWS đang hoạt động.
2.  **AWS CLI:** Đã được cài đặt và cấu hình trên máy tính của bạn.
    *   Chạy lệnh `aws configure` và nhập `AWS Access Key ID` và `AWS Secret Access Key` của bạn.
3.  **Tài khoản MongoDB Atlas:** Đã tạo một cluster miễn phí (M0) và có chuỗi kết nối.
4.  **Mã nguồn ứng dụng:** Đã được cập nhật để đọc cấu hình từ AWS Parameter Store và loại bỏ Eureka Client.
5.  **Tệp JAR ứng dụng:** Đã đóng gói ứng dụng thành một tệp JAR thực thi bằng lệnh `mvn clean package`. Tệp JAR sẽ nằm trong thư mục `target/`.

---

## Bước 1: Cấu hình AWS Parameter Store

Đây là nơi chúng ta sẽ lưu trữ các thông tin cấu hình nhạy cảm một cách an toàn.

1.  Truy cập dịch vụ **AWS Systems Manager** trong AWS Console.
2.  Trong menu bên trái, chọn **Parameter Store**.
3.  Nhấp vào nút **Create parameter**.
4.  Tạo lần lượt các tham số sau:

    *   **Tham số 1: Chuỗi kết nối MongoDB**
        *   **Name:** `/config/ojt_prj/mongodb/uri`
        *   **Type:** `SecureString` (Để AWS mã hóa giá trị)
        *   **Value:** Dán chuỗi kết nối MongoDB Atlas của bạn vào đây. (Ví dụ: `mongodb+srv://user:<password>@cluster0.xxxxx.mongodb.net/ojt_prj_db?retryWrites=true&w=majority`)

    *   **Tham số 2: Khóa bí mật JWT**
        *   **Name:** `/config/ojt_prj/jwt/secret`
        *   **Type:** `SecureString`
        *   **Value:** Dán khóa bí mật JWT của bạn vào đây.

    *   **Tham số 3: Tên S3 Bucket (sẽ tạo ở bước sau)**
        *   **Name:** `/config/ojt_prj/aws/s3/bucket-name`
        *   **Type:** `String`
        *   **Value:** `chúng-ta-sẽ-cập-nhật-giá-trị-này-sau`

---

## Bước 2: Tạo S3 Bucket để lưu trữ tệp

1.  Truy cập dịch vụ **S3** trong AWS Console.
2.  Nhấp vào **Create bucket**.
3.  **Bucket name:** Đặt một tên **duy nhất trên toàn cầu**. Ví dụ: `ojt-prj-file-storage-yourname-randomnumber`.
4.  **AWS Region:** Chọn vùng bạn dự định triển khai ứng dụng (ví dụ: `ap-northeast-2` - Seoul).
5.  **Block Public Access settings for this bucket:**
    *   **Bỏ chọn (uncheck)** ô `Block all public access`.
    *   Một cảnh báo sẽ hiện ra, hãy đánh dấu vào ô xác nhận `I acknowledge that the current settings might result in this bucket and the objects within becoming public.`
    *   **Lý do:** Điều này là cần thiết để các tệp bạn tải lên có thể được truy cập thông qua URL công khai.
6.  Giữ nguyên các cài đặt còn lại và nhấp **Create bucket**.
7.  **Cập nhật Parameter Store:**
    *   Quay lại **Parameter Store**.
    *   Tìm và chọn tham số `/config/ojt_prj/aws/s3/bucket-name`.
    *   Nhấp **Edit**, dán tên bucket bạn vừa tạo vào ô **Value**, và nhấp **Save changes**.

---

## Bước 3: Triển khai ứng dụng với AWS Elastic Beanstalk (EB)

1.  Truy cập dịch vụ **Elastic Beanstalk** trong AWS Console.
2.  Nhấp **Create Application**.
    *   **Application name:** `ojt-prj-app`
    *   Nhấp **Create**.
3.  Trong trang ứng dụng vừa tạo, nhấp **Create new environment**.
4.  **Environment tier:** Chọn `Web server environment`.
5.  **Application information:** Tên ứng dụng sẽ được điền sẵn.
6.  **Platform:**
    *   **Platform:** Chọn `Java`.
    *   **Platform branch:** Chọn một phiên bản tương ứng với Java 17, ví dụ: `Corretto 17 running on 64bit Amazon Linux 2`.
7.  **Application code:**
    *   Chọn `Upload your code`.
    *   **Source code origin:** Nhấp **Choose file** và tải lên tệp `ojt_prj-0.0.1-SNAPSHOT.jar` đã được đóng gói.
8.  Nhấp vào nút **Configure more options**.

### Cấu hình chi tiết cho Môi trường EB

*   **Mục Security:**
    1.  Cuộn xuống mục `Security` và nhấp **Edit**.
    2.  Ghi nhớ giá trị trong ô **IAM instance profile**. Nó thường có tên là `aws-elasticbeanstalk-ec2-role`.
    3.  **Mở một tab trình duyệt mới** và truy cập dịch vụ **IAM**.
    4.  Trong menu bên trái của IAM, chọn `Roles`.
    5.  Tìm và nhấp vào role có tên bạn vừa ghi nhớ (`aws-elasticbeanstalk-ec2-role`).
    6.  Trong tab `Permissions`, nhấp vào nút `Add permissions` -> `Attach policies`.
    7.  Tìm và đánh dấu chọn vào 2 policies sau:
        *   `AmazonS3FullAccess` (Cho phép ứng dụng đọc/ghi trên S3)
        *   `AmazonSSMReadOnlyAccess` (Cho phép ứng dụng đọc cấu hình từ Parameter Store)
    8.  Nhấp **Add permissions**.
    9.  Quay lại tab cấu hình Elastic Beanstalk.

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

## Bước 4: Thiết lập API Gateway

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
    *   Giữ nguyên các cài đặt và nhấp **Create Resource**.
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

Sau khi triển khai, bạn sẽ nhận được một **Invoke URL**. Đây chính là địa chỉ API chính thức, duy nhất mà các ứng dụng client sẽ sử dụng để giao tiếp với hệ thống của bạn.
