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
----fontend----
* <!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <title>Advanced Chat Client</title>
    <script src="https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/@stomp/stompjs@7.0.0/bundles/stomp.umd.min.js"></script>
    <style>
        body { font-family: Arial, sans-serif; max-width: 800px; margin: auto; padding: 20px; background-color: #f4f4f9; }
        h1, h3 { color: #333; }
        .control-group, .send-group { margin-bottom: 15px; padding: 15px; background: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }
        input[type="text"], textarea { width: 95%; padding: 10px; margin-bottom: 10px; border-radius: 4px; border: 1px solid #ccc; font-size: 14px; }
        textarea { resize: vertical; }
        button { padding: 10px 15px; border: none; border-radius: 4px; color: white; cursor: pointer; font-size: 14px; margin-right: 5px; transition: background-color 0.2s; vertical-align: middle;}
        #connectBtn, #sendBtn { background-color: #007bff; }
        #disconnectBtn { background-color: #dc3545; }
        button:disabled { background-color: #ccc; cursor: not-allowed; }
        #log { border: 1px solid #ddd; height: 400px; overflow-y: scroll; padding: 10px; background-color: #fff; border-radius: 4px; }
        .message { margin-bottom: 10px; padding: 10px; border-radius: 8px; word-wrap: break-word; max-width: 80%; }
        .sent { background-color: #dcf8c6; margin-left: auto; }
        .received { background-color: #f1f0f0; margin-right: auto; }
        .info { color: #888; text-align: center; font-style: italic; }
        .error { color: red; font-weight: bold; }
        .message img, .message audio, .file-attachment { max-width: 100%; height: auto; border-radius: 5px; margin-top: 5px; display: block; }
        .file-attachment { background: #e9ecef; padding: 10px; border-radius: 5px; display: flex; align-items: center; text-decoration: none; color: #333; }
        .file-icon { font-size: 24px; margin-right: 10px; }
        .file-info { display: flex; flex-direction: column; }
        .file-name { font-weight: bold; }
        .file-size { font-size: 12px; color: #666; }
        .send-controls { display: flex; align-items: center; }
        #messageText { flex-grow: 1; margin-right: 5px; }
        #recordBtn.recording { background-color: #ff4136; animation: pulse 1s infinite; }
        @keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(255, 65, 54, 0.7); } 70% { box-shadow: 0 0 0 10px rgba(255, 65, 54, 0); } 100% { box-shadow: 0 0 0 0 rgba(255, 65, 54, 0); } }
    </style>
</head>
<body>
    <h1>Advanced Chat Client</h1>

    <div class="control-group">
        <div><label for="token">JWT Token:</label><textarea id="token" rows="3"></textarea></div>
        <div><label for="roomId">Room ID:</label><input type="text" id="roomId" /></div>
        <button id="connectBtn" onclick="connect()">Connect</button>
        <button id="disconnectBtn" onclick="disconnect()" disabled>Disconnect</button>
    </div>

    <div class="send-group">
        <label>New Message:</label>
        <div class="send-controls">
            <input type="text" id="messageText" placeholder="Type a message..." onkeydown="if(event.key === 'Enter') sendTextMessage();"/>
            <button id="recordBtn">🎤</button>
            <button id="attachFileBtn">📎</button>
            <button id="sendBtn" onclick="sendTextMessage()" disabled>Send</button>
        </div>
        <input type="file" id="fileInput" style="display: none" onchange="handleFileSelect(event)"/>
    </div>

    <h3>Message Log:</h3>
    <div id="log"></div>

    <script>
        let stompClient = null;
        let currentUserId = null;
        let mediaRecorder;
        let audioChunks = [];
        const logDiv = document.getElementById("log");

        const recordBtn = document.getElementById('recordBtn');
        const attachFileBtn = document.getElementById('attachFileBtn');
        const fileInput = document.getElementById('fileInput');

        // --- Ghi âm ---
        recordBtn.addEventListener('mousedown', startRecording);
        recordBtn.addEventListener('mouseup', stopRecording);
        recordBtn.addEventListener('touchstart', startRecording);
        recordBtn.addEventListener('touchend', stopRecording);
        
        // --- Đính kèm file ---
        attachFileBtn.addEventListener('click', () => fileInput.click());

        function logMessage(msgData, type) {
            const p = document.createElement("p");
            const senderId = msgData.senderId || 'System(Error)';
            
            // Xác định tin nhắn gửi đi hay nhận được
            const messageType = (senderId === currentUserId) ? 'sent' : 'received';
            p.className = `message ${messageType}`;

            const sender = document.createElement("strong");
            sender.textContent = `${senderId}: `;
            p.appendChild(sender);

            if (msgData.content) {
                const contentSpan = document.createElement("span");
                contentSpan.textContent = msgData.content;
                p.appendChild(contentSpan);
            }

            const br = document.createElement("br");

            switch (msgData.type) {
                case 'IMAGE':
                    if (msgData.fileUrl) {
                        p.appendChild(br);
                        const img = document.createElement("img");
                        img.src = msgData.fileUrl;
                        p.appendChild(img);
                    }
                    break;
                case 'VOICE':
                    if (msgData.fileUrl) {
                        p.appendChild(br);
                        const audio = document.createElement("audio");
                        audio.controls = true;
                        audio.src = msgData.fileUrl;
                        p.appendChild(audio);
                    }
                    break;
                case 'FILE':
                    if (msgData.fileUrl && msgData.fileMetadata) {
                         p.appendChild(br);
                        const link = document.createElement('a');
                        link.href = msgData.fileUrl;
                        link.className = 'file-attachment';
                        link.target = '_blank'; // Mở trong tab mới
                        link.download = msgData.fileMetadata.fileName; // Gợi ý tên file khi tải về

                        const icon = document.createElement('span');
                        icon.className = 'file-icon';
                        icon.textContent = getFileIcon(msgData.fileMetadata.mimeType);
                        
                        const info = document.createElement('div');
                        info.className = 'file-info';
                        
                        const name = document.createElement('span');
                        name.className = 'file-name';
                        name.textContent = msgData.fileMetadata.originalName;
                        
                        const size = document.createElement('span');
                        size.className = 'file-size';
                        size.textContent = formatBytes(msgData.fileMetadata.size);
                        
                        info.appendChild(name);
                        info.appendChild(size);
                        link.appendChild(icon);
                        link.appendChild(info);
                        p.appendChild(link);
                    }
                    break;
            }
            logDiv.appendChild(p);
            logDiv.scrollTop = logDiv.scrollHeight;
        }
        
        function logSystemMessage(message, type = 'info') {
             const p = document.createElement("p");
             p.className = `message ${type}`;
             p.textContent = `[${new Date().toLocaleTimeString()}] ${message}`;
             logDiv.appendChild(p);
             logDiv.scrollTop = logDiv.scrollHeight;
        }

        async function startRecording() {
            if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
                return logSystemMessage('Recording not supported on this browser.', 'error');
            }
            try {
                const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
                mediaRecorder = new MediaRecorder(stream);
                mediaRecorder.start();
                recordBtn.classList.add('recording');
                logSystemMessage('Recording started...', 'info');

                mediaRecorder.ondataavailable = event => {
                    audioChunks.push(event.data);
                };

                mediaRecorder.onstop = () => {
                    const audioBlob = new Blob(audioChunks, { type: 'audio/webm' });
                    audioChunks = [];
                    const audioFile = new File([audioBlob], `voice-message-${Date.now()}.webm`, { type: 'audio/webm' });
                    uploadAndSendMessage(audioFile, 'VOICE');
                    stream.getTracks().forEach(track => track.stop()); // Tắt stream
                };
            } catch (err) {
                logSystemMessage('Could not start recording. Please grant microphone permission.', 'error');
                console.error('getUserMedia error:', err);
            }
        }

        function stopRecording() {
            if (mediaRecorder && mediaRecorder.state === 'recording') {
                mediaRecorder.stop();
                recordBtn.classList.remove('recording');
                logSystemMessage('Recording stopped, sending voice message...', 'info');
            }
        }

        function handleFileSelect(event) {
            const file = event.target.files[0];
            if (file) {
                uploadAndSendMessage(file, 'FILE');
            }
            fileInput.value = ''; // Reset để có thể chọn lại cùng 1 file
        }

        async function uploadAndSendMessage(file, type) {
             if (!stompClient || !stompClient.connected) return logSystemMessage("Not connected.", "error");
            logSystemMessage(`Uploading ${type.toLowerCase()}...`, 'info');
            try {
                const uploadUrl = "http://localhost:8080/api/v1/files/upload";
                const formData = new FormData();
                formData.append("file", file);

                const response = await fetch(uploadUrl, { method: "POST", body: formData });
                if (!response.ok) {
                    const errorText = await response.text();
                    throw new Error(`Upload failed: ${response.status} - ${errorText}`);
                }
                
                const { fileUrl, metadata } = await response.json();

                const chatMessage = {
                    senderId: currentUserId,
                    type: type,
                    content: (type === 'FILE' || type === 'VOICE') ? file.name : '',
                    fileUrl: fileUrl,
                    fileMetadata: metadata
                };

                const roomId = document.getElementById("roomId").value.trim();
                stompClient.publish({
                    destination: `/app/chat.sendMessage/${roomId}`,
                    body: JSON.stringify(chatMessage),
                });
            } catch (error) {
                logSystemMessage(`Error sending ${type.toLowerCase()}: ${error.message}`, "error");
                console.error(error);
            }
        }
        
        function sendTextMessage() {
             const textContent = document.getElementById("messageText").value;
             if (!textContent.trim()) return;
             if (!stompClient || !stompClient.connected) return logSystemMessage("Not connected.", "error");

             const chatMessage = {
                senderId: currentUserId,
                 type: "TEXT",
                 content: textContent,
             };
             const roomId = document.getElementById("roomId").value.trim();
             stompClient.publish({
                 destination: `/app/chat.sendMessage/${roomId}`,
                 body: JSON.stringify(chatMessage),
             });
             document.getElementById("messageText").value = "";
        }
        
        // --- Các hàm phụ trợ ---
        function getFileIcon(mimeType) {
            if (mimeType.includes('pdf')) return '📄';
            if (mimeType.includes('word')) return '📝';
            if (mimeType.includes('excel') || mimeType.includes('spreadsheet')) return '📊';
            return '📁';
        }

        function formatBytes(bytes, decimals = 2) {
            if (bytes === 0) return '0 Bytes';
            const k = 1024;
            const dm = decimals < 0 ? 0 : decimals;
            const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
            const i = Math.floor(Math.log(bytes) / Math.log(k));
            return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i];
        }
        
        // --- Các hàm kết nối giữ nguyên ---
        function connect() {
             const token = document.getElementById("token").value.trim();
             const roomId = document.getElementById("roomId").value.trim();
             if (!token || !roomId) return logSystemMessage("Token and Room ID are required!", "error");

             try {
                currentUserId = parseJwt(token).sub;
                if (!currentUserId) throw new Error();
                logSystemMessage(`Attempting connect as user: ${currentUserId}`, "info");
             } catch (e) {
                logSystemMessage("Invalid JWT token provided!", "error");
                currentUserId = null;
                return;
             }
             
             logSystemMessage("Attempting to connect...", "info");
             stompClient = new StompJs.Client({
                webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
                connectHeaders: { Authorization: `Bearer ${token}` },
                reconnectDelay: 5000,
             });

             stompClient.onConnect = (frame) => {
                logSystemMessage("CONNECTED to STOMP server!", "info");
                document.getElementById("connectBtn").disabled = true;
                document.getElementById("disconnectBtn").disabled = false;
                document.getElementById("sendBtn").disabled = false;

                const topic = `/topic/room/${roomId}`;
                logSystemMessage(`Subscribing to ${topic}...`, "info");
                stompClient.subscribe(topic, (message) => {
                    try {
                        const msgBody = JSON.parse(message.body);
                        logMessage(msgBody); 
                    } catch (e) {
                        logSystemMessage("Error parsing received message: " + message.body, "error");
                    }
                });
             };

             stompClient.onStompError = (frame) => {
                logSystemMessage(`Broker reported error: ${frame.headers["message"]}.`, "error");
             };
             stompClient.onWebSocketError = (event) => {
                logSystemMessage("Connection ERROR: Whoops! Lost connection to the server.", "error");
                disconnect(true);
             };
             stompClient.activate();
        }

        function disconnect(isError = false) {
            if (stompClient) stompClient.deactivate();
            if (!isError) logSystemMessage("Disconnected.", "info");
            document.getElementById("connectBtn").disabled = false;
            document.getElementById("disconnectBtn").disabled = true;
            document.getElementById("sendBtn").disabled = true;
            stompClient = null;
            currentUserId = null;
        }

        function parseJwt (token) {
            try {
                const base64Url = token.split('.')[1];
                const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
                const jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
                    return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
                }).join(''));
                return JSON.parse(jsonPayload);
            } catch (e) { return null; }
        }
    </script>
</body>
</html>

