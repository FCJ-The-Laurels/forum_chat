package com.example.ojt_prj;

import com.example.ojt_prj.security.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

// We no longer need @EnableDiscoveryClient as we are not using Eureka anymore.
@SpringBootApplication
@EnableMongoAuditing
@Import(SecurityConfig.class) // Force Spring to load our security configuration
public class OjtPrjApplication {

	public static void main(String[] args) {
		SpringApplication.run(OjtPrjApplication.class, args);
	}

}
/**
 *
 * <!DOCTYPE html>
 * <html lang="en">
 *   <head>
 *     <meta charset="UTF-8" />
 *     <title>WebSocket Combined Client</title>
 *     <script src="https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js"></script>
 *     <script src="https://cdn.jsdelivr.net/npm/@stomp/stompjs@7.0.0/bundles/stomp.umd.min.js"></script>
 *     <style>
 *       body {
 *         font-family: Arial, sans-serif;
 *         max-width: 800px;
 *         margin: auto;
 *         padding: 20px;
 *         background-color: #f4f4f9;
 *       }
 *       h1,
 *       h3 {
 *         color: #333;
 *       }
 *       .control-group,
 *       .send-group {
 *         margin-bottom: 15px;
 *         padding: 15px;
 *         background: white;
 *         border-radius: 8px;
 *         box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
 *       }
 *       label {
 *         display: block;
 *         margin-bottom: 5px;
 *         font-weight: bold;
 *         color: #555;
 *       }
 *       input[type="text"],
 *       textarea {
 *         width: 95%;
 *         padding: 10px;
 *         border-radius: 4px;
 *         border: 1px solid #ccc;
 *         font-size: 14px;
 *       }
 *       textarea {
 *         resize: vertical;
 *       }
 *       button {
 *         padding: 10px 15px;
 *         border: none;
 *         border-radius: 4px;
 *         color: white;
 *         cursor: pointer;
 *         font-size: 14px;
 *         transition: background-color 0.2s;
 *       }
 *       #connectBtn,
 *       #sendBtn {
 *         background-color: #007bff;
 *       }
 *       #disconnectBtn {
 *         background-color: #dc3545;
 *       }
 *       button:disabled {
 *         background-color: #ccc;
 *         cursor: not-allowed;
 *       }
 *       #log {
 *         border: 1px solid #ddd;
 *         height: 400px;
 *         overflow-y: scroll;
 *         padding: 10px;
 *         background-color: #fff;
 *         border-radius: 4px;
 *       }
 *       .message {
 *         margin-bottom: 8px;
 *         padding: 8px;
 *         border-radius: 5px;
 *         word-wrap: break-word;
 *       }
 *       .sent {
 *         background-color: #e7f3ff;
 *         text-align: right;
 *       }
 *       .received {
 *         background-color: #f1f0f0;
 *       }
 *       .info {
 *         color: #888;
 *         text-align: center;
 *         font-style: italic;
 *       }
 *       .error {
 *         color: red;
 *         font-weight: bold;
 *       }
 *       .message-content img {
 *         max-width: 100%;
 *         height: auto;
 *         border-radius: 5px;
 *         margin-top: 5px;
 *       }
 *       #image-preview-container {
 *         margin-top: 10px;
 *         position: relative;
 *         display: inline-block;
 *       }
 *       #image-preview {
 *         max-width: 100px;
 *         max-height: 100px;
 *         border-radius: 5px;
 *       }
 *       #remove-image-btn {
 *         position: absolute;
 *         top: -5px;
 *         right: -5px;
 *         background: red;
 *         color: white;
 *         border-radius: 50%;
 *         width: 20px;
 *         height: 20px;
 *         border: none;
 *         cursor: pointer;
 *         font-size: 12px;
 *         line-height: 20px;
 *         text-align: center;
 *       }
 *     </style>
 *   </head>
 *   <body>
 *     <h1>WebSocket Combined Client</h1>
 *
 *     <div class="control-group">
 *       <div>
 *         <label for="token">JWT Token:</label>
 *         <textarea id="token" rows="3"></textarea>
 *       </div>
 *       <div>
 *         <label for="roomId">Room ID:</label>
 *         <input type="text" id="roomId" />
 *       </div>
 *       <button id="connectBtn" onclick="connect()">Connect</button>
 *       <button id="disconnectBtn" onclick="disconnect()" disabled>
 *         Disconnect
 *       </button>
 *     </div>
 *
 *     <div class="send-group">
 *       <label for="messageText">Text & Image:</label>
 *       <input
 *         type="text"
 *         id="messageText"
 *         placeholder="Type a message..."
 *         onkeydown="if(event.key === 'Enter') sendMessage();"
 *       />
 *       <input
 *         type="file"
 *         id="imageFile"
 *         accept="image/*"
 *         style="display: none"
 *         onchange="previewImage(event)"
 *       />
 *       <button
 *         onclick="document.getElementById('imageFile').click()"
 *         style="background-color: #5cb85c"
 *       >
 *         📷
 *       </button>
 *       <button id="sendBtn" onclick="sendMessage()" disabled>Send</button>
 *       <div id="image-preview-container" style="display: none">
 *         <img id="image-preview" src="" alt="Image Preview" />
 *         <button id="remove-image-btn" onclick="removeImage()">X</button>
 *       </div>
 *     </div>
 *
 *     <h3>Message Log:</h3>
 *     <div id="log"></div>
 *
 *     <script>
 *       let stompClient = null;
 *       let selectedFile = null;
 *       const logDiv = document.getElementById("log");
 *
 *       function logMessage(msgData, type = "info") {
 *         const p = document.createElement("p");
 *         p.className = `message ${type}`;
 *         const time = `[${new Date().toLocaleTimeString()}]`;
 *
 *         if (typeof msgData === "object") {
 *           const sender = document.createElement("strong");
 *           sender.textContent = `${msgData.senderId}: `;
 *           p.appendChild(sender);
 *
 *           const contentSpan = document.createElement("span");
 *           contentSpan.textContent = msgData.content || "";
 *           p.appendChild(contentSpan);
 *
 *           if (msgData.imageUrl) {
 *             const img = document.createElement("img");
 *             img.src = msgData.imageUrl;
 *             const br = document.createElement("br");
 *             p.appendChild(br);
 *             p.appendChild(img);
 *           }
 *         } else {
 *           p.textContent = `${time} ${msgData}`;
 *         }
 *
 *         logDiv.appendChild(p);
 *         logDiv.scrollTop = logDiv.scrollHeight;
 *       }
 *
 *       function connect() {
 *         const token = document.getElementById("token").value.trim();
 *         const roomId = document.getElementById("roomId").value.trim();
 *         if (!token || !roomId) {
 *           return logMessage("Token and Room ID are required!", "error");
 *         }
 *
 *         logMessage("Attempting to connect...");
 *
 *         // ✅ SỬA LỖI Ở ĐÂY:
 *         // Cấu hình Stomp client để sử dụng SockJS làm phương tiện kết nối.
 *         stompClient = new StompJs.Client({
 *           // Không dùng brokerURL, thay vào đó dùng webSocketFactory.
 *           webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
 *
 *           connectHeaders: { Authorization: `Bearer ${token}` },
 *           debug: (str) => {
 *             console.log(new Date(), str);
 *           },
 *           reconnectDelay: 5000,
 *         });
 *
 *         stompClient.onConnect = (frame) => {
 *           logMessage("CONNECTED to STOMP server!", "info");
 *           document.getElementById("connectBtn").disabled = true;
 *           document.getElementById("disconnectBtn").disabled = false;
 *           document.getElementById("sendBtn").disabled = false;
 *
 *           const topic = `/topic/room/${roomId}`;
 *           logMessage(`Subscribing to ${topic}...`, "info");
 *           stompClient.subscribe(topic, (message) => {
 *             const msgBody = JSON.parse(message.body);
 *             logMessage(msgBody, "received");
 *           });
 *         };
 *
 *         stompClient.onStompError = (frame) => {
 *           logMessage(
 *             `Broker reported error: ${frame.headers["message"]}. Details: ${frame.body}`,
 *             "error"
 *           );
 *         };
 *         stompClient.onWebSocketError = (event) => {
 *           logMessage(
 *             "Connection ERROR: Whoops! Lost connection to the server.",
 *             "error"
 *           );
 *           disconnect(true);
 *         };
 *
 *         stompClient.activate();
 *       }
 *
 *       function disconnect(isError = false) {
 *         if (stompClient) {
 *           stompClient.deactivate();
 *         }
 *         if (!isError) logMessage("Disconnected.", "info");
 *         document.getElementById("connectBtn").disabled = false;
 *         document.getElementById("disconnectBtn").disabled = true;
 *         document.getElementById("sendBtn").disabled = true;
 *         stompClient = null;
 *       }
 *
 *       async function sendMessage() {
 *         const textContent = document.getElementById("messageText").value;
 *         const roomId = document.getElementById("roomId").value.trim();
 *         const destination = `/app/chat.sendMessage/${roomId}`;
 *
 *         if (!stompClient) return logMessage("Not connected.", "error");
 *         if (!textContent && !selectedFile)
 *           return logMessage("Cannot send an empty message.", "error");
 *
 *         const chatMessage = {
 *           type: "TEXT",
 *           content: textContent,
 *           imageUrl: null,
 *         };
 *
 *         if (selectedFile) {
 *           logMessage("Uploading image...", "info");
 *           try {
 *             const uploadUrl = "http://localhost:8080/api/v1/files/upload";
 *             const formData = new FormData();
 *             formData.append("file", selectedFile);
 *
 *             const response = await fetch(uploadUrl, {
 *               method: "POST",
 *               body: formData,
 *             });
 *
 *             if (!response.ok) {
 *               throw new Error(
 *                 `Image upload failed with status: ${response.status}`
 *               );
 *             }
 *
 *             const imageUrl = await response.text();
 *             chatMessage.type = "IMAGE";
 *             chatMessage.imageUrl = imageUrl;
 *             logMessage("Image uploaded successfully!", "info");
 *           } catch (error) {
 *             logMessage(`Error sending image: ${error.message}`, "error");
 *             console.error(error);
 *             return;
 *           }
 *         }
 *
 *         stompClient.publish({
 *           destination: destination,
 *           body: JSON.stringify(chatMessage),
 *         });
 *
 *         document.getElementById("messageText").value = "";
 *         removeImage();
 *       }
 *
 *       function previewImage(event) {
 *         const file = event.target.files[0];
 *         if (file) {
 *           selectedFile = file;
 *           const reader = new FileReader();
 *           reader.onload = (e) => {
 *             document.getElementById("image-preview").src = e.target.result;
 *             document.getElementById("image-preview-container").style.display =
 *               "inline-block";
 *           };
 *           reader.readAsDataURL(file);
 *         }
 *       }
 *
 *       function removeImage() {
 *         selectedFile = null;
 *         document.getElementById("imageFile").value = "";
 *         document.getElementById("image-preview-container").style.display =
 *           "none";
 *         document.getElementById("image-preview").src = "";
 *       }
 *     </script>
 *   </body>
 * </html>
 * 
 */