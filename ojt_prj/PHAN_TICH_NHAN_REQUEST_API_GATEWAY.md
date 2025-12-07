# PHÂN TÍCH CÁCH NHẬN REQUEST TỪ API GATEWAY

## TÓM TẮT

Tài liệu này phân tích chi tiết cách Spring Boot application nhận và xử lý request từ AWS API Gateway, bao gồm flow từ client đến backend service và các thành phần tham gia.

---

## 1. KIẾN TRÚC TỔNG QUAN

### 1.1. Sơ đồ luồng request

```
┌─────────────┐
│   Client    │ (Internet)
│  (Browser)  │
└──────┬──────┘
       │ HTTPS
       │ Authorization: Bearer <JWT_TOKEN>
       ↓
┌─────────────────────────────────────┐
│      API Gateway (Public)           │
│  - REST API: vuds39de1b             │
│  - Cognito Authorizer               │
│  - Validate JWT token               │
└──────┬──────────────────────────────┘
       │ HTTP (Internal VPC)
       │ Chỉ header: Authorization: Bearer <JWT_TOKEN>
       │ (Token chỉ nằm trong header, không có trong body)
       ↓
┌─────────────────────────────────────┐
│  Network Load Balancer (Internal)   │
│  - Scheme: internal                 │
│  - Protocol: HTTP                   │
└──────┬──────────────────────────────┘
       │ HTTP
       │ Authorization: Bearer <JWT_TOKEN>
       ↓
┌─────────────────────────────────────┐
│   EC2 Instance (Private Subnet)     │
│   - IP: 172.0.0.x                   │
│   - Port: 8080                      │
│   - Spring Boot Application          │
└─────────────────────────────────────┘
```

### 1.2. Các thành phần chính

1. **API Gateway (REST API)**
   - API ID: `vuds39de1b`
   - Endpoint: `vuds39de1b.execute-api.ap-southeast-1.amazonaws.com`
   - Authorizer: Cognito User Pools
   - User Pool: `us-east-1_dskUsnKt3`

2. **Network Load Balancer**
   - Name: `leaflungs-userinfo-nlb`
   - Scheme: `internal` (chỉ accessible từ trong VPC)
   - Protocol: HTTP

3. **Backend Service (Spring Boot)**
   - Chạy trên EC2 trong private subnet
   - Port: 8080
   - Framework: Spring Boot với Spring Security

---

## 2. FLOW CHI TIẾT CỦA REQUEST

### 2.1. Bước 1: Client gửi request (HTTPS)

**Request từ client:**
```http
GET /api/v1/chat-rooms/me HTTP/1.1
Host: vuds39de1b.execute-api.ap-southeast-1.amazonaws.com
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json
```

**Đặc điểm:**
- Protocol: **HTTPS** (bảo mật khi truyền qua Internet)
- Token được gửi trong header `Authorization` với format `Bearer <token>`
- Request đi qua Internet đến API Gateway public endpoint

### 2.2. Bước 2: API Gateway xử lý và validate token

**Cấu hình Authorizer:**
```json
{
  "id": "nchffw",
  "name": "leaflungs-cognito-authorizer",
  "type": "COGNITO_USER_POOLS",
  "providerARNs": [
    "arn:aws:cognito-idp:us-east-1:140570829989:userpool/us-east-1_dskUsnKt3"
  ],
  "authType": "cognito_user_pools",
  "identitySource": "method.request.header.Authorization"
}
```

**Quá trình xử lý:**

1. **API Gateway đọc token từ header:**
   - Tìm header `Authorization` (theo cấu hình `identitySource`)
   - Extract token sau prefix `Bearer `

2. **Validate token với Cognito:**
   - Gửi token đến Cognito User Pool để validate
   - Cognito kiểm tra:
     - ✅ Token signature (chữ ký hợp lệ)
     - ✅ Token expiration (chưa hết hạn)
     - ✅ Token issuer (phải match với User Pool)
     - ✅ Token audience (phải match với Client ID)

3. **Kết quả validation:**
   - ✅ **Token hợp lệ:** Forward request đến backend
   - ❌ **Token không hợp lệ:** Trả về `401 Unauthorized`, không forward request

### 2.3. Bước 3: API Gateway forward request (HTTP trong VPC)

**Request được forward:**
```http
GET /api/v1/chat-rooms/me HTTP/1.1
Host: leaflungs-userinfo-nlb-3c1d58c7a3d41477.elb.ap-southeast-1.amazonaws.com
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
X-Forwarded-For: <client-ip>
X-Forwarded-Proto: https
```

**Đặc điểm quan trọng:**
- Protocol: **HTTP** (giao tiếp nội bộ trong VPC, không cần HTTPS)
- **Token chỉ nằm trong HTTP header `Authorization`, KHÔNG có trong body**
- API Gateway forward toàn bộ request (headers + body nếu có), nhưng token chỉ ở header
- Thêm các header như `X-Forwarded-For`, `X-Forwarded-Proto`
- Request đi trong VPC, không ra ngoài Internet
- Body của request (nếu có) vẫn được forward, nhưng token authentication chỉ dựa vào header

### 2.4. Bước 4: Network Load Balancer route request

**Chức năng:**
- Nhận request từ API Gateway
- Route request đến EC2 instance trong target group
- Giữ nguyên tất cả headers, bao gồm `Authorization`

**Request đến EC2:**
```http
GET /api/v1/chat-rooms/me HTTP/1.1
Host: 172.0.0.x:8080
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
X-Forwarded-For: <client-ip>
```

### 2.5. Bước 5: Spring Boot nhận request

**Flow trong Spring Boot:**

#### 5.1. Servlet Container nhận request
- Tomcat (embedded trong Spring Boot) nhận HTTP request
- Port: 8080
- Protocol: HTTP
- **Token chỉ có trong HTTP header `Authorization`, không có trong body**

#### 5.2. Spring Security Filter Chain xử lý

**SecurityConfig.java:**
```28:58:ojt_prj/src/main/java/com/example/ojt_prj/security/SecurityConfig.java
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Áp dụng cấu hình CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. Vô hiệu hóa CSRF
                .csrf(csrf -> csrf.disable())

                // 3. (Tùy chọn) Thêm header để tương thích tốt hơn với SockJS (khi nó dùng iframe)
                .headers(headers ->
                        headers.addHeaderWriter(new XFrameOptionsHeaderWriter(XFrameOptionsHeaderWriter.XFrameOptionsMode.SAMEORIGIN))
                )

                // 4. Cấu hình session là STATELESS
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 5. Cấu hình quy tắc cho các request
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/internal/api/**",
                                "/api/v1/files/upload",
                                "/uploads/**",
                                "/ws/**" // Quan trọng cho WebSocket
                        ).permitAll()
                        .requestMatchers("/api/v1/**").authenticated()
                        .anyRequest().authenticated()
                )

                // 6. Thêm bộ lọc JWT
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
```

**Các filter được thực thi:**
1. CORS Filter
2. **JwtAuthenticationFilter** (custom filter)
3. UsernamePasswordAuthenticationFilter
4. Authorization Filter

#### 5.3. JwtAuthenticationFilter xử lý token

**JwtAuthenticationFilter.java:**
```22:36:ojt_prj/src/main/java/com/example/ojt_prj/security/JwtAuthenticationFilter.java
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                Authentication authentication = tokenProvider.getAuthentication(jwt);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            // In case of error, don't set the security context
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }
```

**Chi tiết xử lý:**

1. **Đọc token từ request (CHỈ từ header, không đọc từ body):**
```39:45:ojt_prj/src/main/java/com/example/ojt_prj/security/JwtAuthenticationFilter.java
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
```
   - **Đọc token CHỈ từ HTTP header `Authorization`, KHÔNG đọc từ body**
   - Kiểm tra format `Bearer <token>`
   - Extract token (bỏ prefix "Bearer ")
   - Lưu ý: Method này chỉ đọc từ `request.getHeader()`, không đọc từ request body

2. **Validate token:**
```98:119:ojt_prj/src/main/java/com/example/ojt_prj/security/JwtTokenProvider.java
    public boolean validateToken(String token) {
        try {
            // ✅ SỬA LẠI: Dùng cú pháp cũ Jwts.parser()
            Jwts.parser() // Sử dụng parser()
                    .setSigningKey(key) // Giữ nguyên
                    .build() // Bỏ .build()
                    .parseClaimsJws(token); // Dùng parseClaimsJws()
            return true;
        } catch (SignatureException ex) {
            log.error("Invalid JWT signature");
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token");
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token");
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token");
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty.");
        } catch (Exception e) { // Bắt lỗi chung phòng trường hợp khác
            log.error("Token validation failed unexpectedly: {}", e.getMessage());
        }
        return false;
    }
```
   - Validate JWT signature với secret key
   - Kiểm tra expiration
   - Kiểm tra format token

3. **Tạo Authentication object:**
```41:81:ojt_prj/src/main/java/com/example/ojt_prj/security/JwtTokenProvider.java
    public Authentication getAuthentication(String token) {
        // ✅ SỬA LẠI: Dùng cú pháp cũ Jwts.parser()
        try {
            Claims claims = Jwts.parser() // Sử dụng parser()
                    .setSigningKey(key) // Giữ nguyên
                    .build() // Bỏ .build()
                    .parseClaimsJws(token) // Dùng parseClaimsJws()
                    .getBody();

            String userId = claims.getSubject();
            if (userId == null) {
                log.error("!!! GetAuthentication ERROR: User ID (sub) not found in JWT");
                return null;
            }

            // Xử lý roles an toàn
            List<String> roles = Optional.ofNullable(claims.get("roles", List.class)).orElse(Collections.emptyList());
            List<GrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            UserPrincipal principal = new UserPrincipal(userId, authorities);

            log.info("Successfully parsed token for user: {}", userId);
            return new UsernamePasswordAuthenticationToken(principal, token, authorities);

        } catch (SignatureException ex) {
            log.error("!!! GetAuthentication ERROR: Invalid JWT signature: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.error("!!! GetAuthentication ERROR: Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("!!! GetAuthentication ERROR: Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("!!! GetAuthentication ERROR: Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("!!! GetAuthentication ERROR: JWT claims string is empty or invalid: {}", ex.getMessage());
        } catch (Exception e) { // Bắt các lỗi khác
            log.error("!!! GetAuthentication ERROR: Unexpected error parsing JWT: {}", e.getMessage(), e);
        }
        return null; // Trả về null nếu có bất kỳ lỗi nào
    }
```
   - Parse JWT token để lấy claims
   - Extract `sub` (user ID) từ claims
   - Extract `roles` từ claims
   - Tạo `UserPrincipal` object
   - Tạo `Authentication` object với principal và authorities

4. **Set vào SecurityContext:**
   - Lưu `Authentication` vào `SecurityContextHolder`
   - Cho phép các component khác access user info qua `@AuthenticationPrincipal`

#### 5.4. Controller nhận request

**ChatRoomController.java:**
```32:36:ojt_prj/src/main/java/com/example/ojt_prj/presantation/controller/ChatRoomController.java
    @GetMapping("/api/v1/chat-rooms/me")
    public ResponseEntity<List<ChatRoomResponse>> getMyChatRooms(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<ChatRoomResponse> chatRooms = chatRoomService.findMyChatRooms(currentUser.getId());
        return ResponseEntity.ok(chatRooms);
    }
```

**Cách hoạt động:**
- Spring MVC route request đến method `getMyChatRooms()`
- `@AuthenticationPrincipal` inject `UserPrincipal` từ `SecurityContext`
- Controller có thể access user ID qua `currentUser.getId()`
- Xử lý business logic và trả về response

---

## 3. CÁC THÀNH PHẦN QUAN TRỌNG

### 3.1. JwtAuthenticationFilter

**Vai trò:**
- Là custom filter trong Spring Security filter chain
- Được thực thi trước `UsernamePasswordAuthenticationFilter`
- Đọc và validate JWT token từ request
- Set authentication context nếu token hợp lệ

**Vị trí trong filter chain:**
```
Request
  ↓
CORS Filter
  ↓
JwtAuthenticationFilter ← Custom filter
  ↓
UsernamePasswordAuthenticationFilter
  ↓
Authorization Filter
  ↓
Controller
```

### 3.2. JwtTokenProvider

**Vai trò:**
- Validate JWT token (signature, expiration)
- Parse JWT token để lấy claims
- Tạo `Authentication` object từ token
- Tạo JWT token mới (cho internal use)

**Các method chính:**
- `validateToken(String token)`: Validate token
- `getAuthentication(String token)`: Parse token và tạo Authentication
- `createToken(String userId, List<String> roles)`: Tạo token mới

### 3.3. UserPrincipal

**Vai trò:**
- Implement `UserDetails` interface
- Lưu thông tin user (ID, authorities)
- Được inject vào controller qua `@AuthenticationPrincipal`

**UserPrincipal.java:**
```11:20:ojt_prj/src/main/java/com/example/ojt_prj/security/UserPrincipal.java
@Getter
public class UserPrincipal implements UserDetails {

    // ✅ SỬA LỖI: Đảm bảo có trường 'id' để lưu ID người dùng
    private final String id;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String id, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.authorities = authorities != null ? authorities : Collections.emptyList();
    }
```

### 3.4. SecurityConfig

**Vai trò:**
- Cấu hình Spring Security
- Định nghĩa security filter chain
- Cấu hình CORS
- Định nghĩa authorization rules

**Các cấu hình quan trọng:**
- Session policy: `STATELESS` (không dùng session)
- CSRF: Disabled (vì dùng JWT)
- CORS: Cho phép specific origins
- Authorization: `/api/v1/**` cần authentication

---

## 4. SECURITY LAYERS

### 4.1. Layer 1: Internet → API Gateway (HTTPS)

**Bảo mật:**
- ✅ HTTPS encryption
- ✅ Cognito token validation
- ✅ DDoS protection (AWS Shield)

**Token location:**
- HTTP header `Authorization: Bearer <token>`
- Được encrypt bởi HTTPS

### 4.2. Layer 2: VPC Internal (HTTP)

**Bảo mật:**
- ✅ VPC isolation (traffic không ra Internet)
- ✅ Security Groups (firewall rules)
- ✅ Network ACLs (subnet-level rules)
- ✅ Private subnets (no public IP)

**Tại sao HTTP là an toàn:**
- Traffic chỉ di chuyển trong AWS network
- Không đi qua public Internet
- Được bảo vệ bởi VPC infrastructure

### 4.3. Layer 3: Application Level (Spring Security)

**Bảo mật:**
- ✅ JWT token validation
- ✅ Spring Security authorization
- ✅ Application-level access control

---

## 5. TOKEN FLOW

### 5.1. Token format và vị trí

**Token CHỈ nằm trong HTTP header, KHÔNG có trong body:**

```
Authorization: Bearer <JWT_TOKEN>
```

**Lưu ý quan trọng:**
- ✅ Token được truyền qua **HTTP header** có tên `Authorization`
- ❌ Token **KHÔNG** được truyền trong request body
- ❌ Token **KHÔNG** được truyền trong query parameters
- ✅ Format chuẩn: `Authorization: Bearer <JWT_TOKEN>`

**Ví dụ request đúng:**
```http
GET /api/v1/chat-rooms/me HTTP/1.1
Host: api.example.com
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Ví dụ request SAI (token trong body):**
```http
POST /api/v1/chat-rooms/me HTTP/1.1
Host: api.example.com
Content-Type: application/json

{
  "token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."  ❌ SAI
}
```

### 5.2. Token format

**JWT Token structure:**
```
eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.  ← Header
eyJzdWIiOiIxMjM0NTY3ODkwIiw...         ← Payload
SflKxwRJSMeKKF2QT4fwpMeJf36POk6y...    ← Signature
```

### 5.3. Token validation tại 2 nơi

1. **API Gateway (Cognito):**
   - Validate với Cognito User Pool
   - Kiểm tra signature, expiration, issuer, audience
   - Nếu không hợp lệ → 401 Unauthorized

2. **Spring Boot (JwtTokenProvider):**
   - Validate với JWT secret key
   - Kiểm tra signature và expiration
   - Parse claims để lấy user info

**Lưu ý:** 
- API Gateway validate với Cognito (public key)
- Spring Boot validate với secret key (có thể khác)
- Cả hai đều cần validate để đảm bảo security

---

## 6. VÍ DỤ REQUEST/RESPONSE

### 6.1. Request từ client

```http
GET /api/v1/chat-rooms/me HTTP/1.1
Host: vuds39de1b.execute-api.ap-southeast-1.amazonaws.com
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyLTEyMyIsInJvbGVzIjpbXX0.xxx
Content-Type: application/json
```

### 6.2. Request đến backend (sau API Gateway)

```http
GET /api/v1/chat-rooms/me HTTP/1.1
Host: 172.0.0.x:8080
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyLTEyMyIsInJvbGVzIjpbXX0.xxx
X-Forwarded-For: 203.0.113.1
X-Forwarded-Proto: https
```

### 6.3. Response từ backend

```http
HTTP/1.1 200 OK
Content-Type: application/json

[
  {
    "id": "room-123",
    "name": "Chat Room 1",
    "createdAt": "2025-01-01T00:00:00Z"
  }
]
```

---

## 7. TROUBLESHOOTING

### 7.1. Token không được truyền

**Triệu chứng:**
- 401 Unauthorized từ API Gateway
- Request không đến backend

**Kiểm tra:**
- Header `Authorization` có được gửi không?
- Format đúng: `Bearer <token>`?
- Tên header đúng: `Authorization` (không phải `authorization`)?

### 7.2. Token không hợp lệ

**Triệu chứng:**
- 401 Unauthorized từ API Gateway
- Log: "Invalid JWT signature" hoặc "Expired JWT token"

**Kiểm tra:**
- Token có hết hạn không?
- Token có được sign bởi đúng Cognito User Pool không?
- Token có đúng format JWT không?

### 7.3. Request không đến backend

**Triệu chứng:**
- API Gateway trả về 401/403
- Không thấy log trong Spring Boot

**Kiểm tra:**
- API Gateway authorizer có được cấu hình đúng không?
- Method có được gán authorizer không?
- Integration với NLB có hoạt động không?

### 7.4. Authentication context không được set

**Triệu chứng:**
- Request đến backend nhưng `@AuthenticationPrincipal` là null
- 403 Forbidden từ Spring Security

**Kiểm tra:**
- Token có được validate thành công không?
- `JwtAuthenticationFilter` có được thực thi không?
- `SecurityContext` có được set không?

---

## 8. BEST PRACTICES

### 8.1. Security

1. **Luôn validate token ở cả 2 nơi:**
   - API Gateway (Cognito) - first line of defense
   - Spring Boot (JwtTokenProvider) - second line of defense

2. **Sử dụng HTTPS ở Internet layer:**
   - Client → API Gateway: HTTPS (bắt buộc)
   - API Gateway → Backend: HTTP (trong VPC, đủ an toàn)

3. **Token expiration:**
   - Set expiration time hợp lý
   - Implement refresh token mechanism

### 8.2. Error Handling

1. **Handle 401 gracefully:**
   - Log error để debug
   - Trả về error message rõ ràng
   - Không expose sensitive information

2. **Handle token expiration:**
   - Auto-refresh token ở client
   - Retry request với token mới

### 8.3. Performance

1. **Token caching:**
   - Cache token ở client side
   - Refresh token trước khi hết hạn

2. **Filter optimization:**
   - `JwtAuthenticationFilter` chỉ validate khi cần
   - Skip validation cho public endpoints

---

## 9. TÓM TẮT

### ✅ Flow hoàn chỉnh:

1. **Client** gửi request với JWT token trong header `Authorization` (HTTPS)
2. **API Gateway** validate token với Cognito, forward request nếu hợp lệ (HTTP trong VPC)
3. **Network Load Balancer** route request đến EC2 instance (HTTP)
4. **Spring Boot** nhận request, `JwtAuthenticationFilter` đọc và validate token
5. **JwtTokenProvider** parse token, tạo `Authentication` object
6. **SecurityContext** được set với authentication
7. **Controller** nhận request, inject `UserPrincipal` qua `@AuthenticationPrincipal`
8. **Business logic** xử lý và trả về response

### ✅ Các điểm quan trọng:

- **Token CHỈ nằm trong HTTP header `Authorization: Bearer <token>`, KHÔNG có trong body**
- Token được đọc từ `request.getHeader("Authorization")`, không đọc từ request body
- HTTPS chỉ cần ở Internet layer (Client → API Gateway)
- HTTP trong VPC là đủ an toàn nhờ VPC isolation
- Token được validate ở 2 nơi: API Gateway (Cognito) và Spring Boot (JWT)
- Spring Security filter chain xử lý authentication trước khi đến controller
- Khi API Gateway forward request, token vẫn chỉ nằm trong header, không có trong body

---

**Lưu ý:** Tài liệu này dựa trên cấu hình hiện tại của project. Mọi thay đổi về infrastructure hoặc security config cần được cập nhật tương ứng.

