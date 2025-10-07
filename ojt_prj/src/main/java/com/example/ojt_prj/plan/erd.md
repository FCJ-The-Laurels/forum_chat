# Entity Relationship Diagram

## PostgreSQL Database

Quản lý các thông tin cố định, có cấu trúc và các mối quan hệ phức tạp như thông tin người dùng, bài viết, quyền truy cập, và các hoạt động quản lý.

## MongoDB Database

Quản lý các dữ liệu thời gian thực, không cấu trúc cố định như tin nhắn, cuộc gọi, và các tương tác trong chat.

# Entity Relationship Diagram

## Database Structure Overview

### PostgreSQL (Relational Data)

- User Management & Authentication
- Profile Information
- Post & Content Management
- Community Moderation
- Subscription & Plan Management
- Access Logging

### MongoDB (Real-time & Dynamic Data)

- Chat & Messages
- Real-time Conversations
- Media Content
- Content Moderation Results

## Các Entity chính

### PostgreSQL Entities

### User

- id (PK)
- username
- email
- password_hash
- full_name
- avatar_url
- role (BASIC/PREMIUM/VIP/COACH/Manager/ADMIN)
- status
- created_at
- updated_at

### Profile

- id (PK)
- user_id (FK)
- bio
- location
- phone_number
- settings_json

### Post

- id (PK)
- author_id (FK)
- content
- media_urls
- privacy_level
- status (DRAFT/PUBLISHED/HIDDEN/DELETED)
- is_pinned
- created_at
- updated_at

### Comment

- id (PK)
- post_id (FK)
- user_id (FK)
- parent_comment_id (FK, null for top-level)
- content
- media_url
- created_at

### Reaction

- id (PK)
- user_id (FK)
- post_id (FK)
- reaction_type (LIKE/CARE/HAHA/SAD...)
- created_at

## MongoDB Collections

### Conversation Collection

```javascript
{
  _id: ObjectId,
  participants: [String],  // Array of user_ids
  type: String,           // "one_to_one" or "community"
  last_message_at: Date,
  metadata: {
    is_active: Boolean,
    total_messages: Number
  }
}
```

### Message Collection

```javascript
{
  _id: ObjectId,
  conversation_id: String,
  sender_id: String,
  content: String,
  type: String,          // "text", "image", "video", "voice", "file"
  moderated: {
    status: String,      // "approved", "rejected"
    reason: String       // Reason if rejected
  },
  media_url: String,     // S3 URL for media content
  read_by: [String],     // Array of user_ids who read the message
  created_at: Date,
  expire_at: Date        // TTL 7 days
}
```

### Call Collection

````javascript
{
  _id: ObjectId,
  conversation_id: String,
  initiator_id: String,
  receiver_id: String,
  type: String,          // "voice" or "video"
  status: String,        // "ongoing", "completed", "missed"
  start_time: Date,
  end_time: Date,
  metadata: {
    duration: Number,
    quality_metrics: Object
  }
}

### Notification

- id (PK)
- user_id (FK)
- sender_id (FK) // Manager who sent the notification
- type (WARNING/CONTENT_REMOVED/ACCOUNT_STATUS)
- content
- is_read
- created_at

### ModeratedContent

- id (PK)
- content_type (POST/COMMENT)
- content_id (FK)
- moderator_id (FK)
- reason
- ai_detection_result
- created_at

### UserWarning

- id (PK)
- user_id (FK)
- moderator_id (FK)
- warning_type (INAPPROPRIATE_CONTENT/POLICY_VIOLATION)
- strike_count
- description
- created_at
- expires_at

## Relationships

```mermaid
erDiagram
    %% PostgreSQL Relationships
    User ||--o{ Profile : has
    User ||--o{ Post : creates
    User ||--o{ Comment : writes
    User ||--o{ Reaction : makes
    Post ||--o{ Comment : has
    Post ||--o{ Reaction : receives
    Comment ||--o{ Comment : has_replies
    User ||--o{ Notification : receives
    User ||--o{ ModeratedContent : moderates
    User ||--o{ UserWarning : receives_warning
    ModeratedContent ||--o| Post : moderates
    ModeratedContent ||--o| Comment : moderates

    %% Cross-Database References (MongoDB references PostgreSQL)
    User ||--o{ "MongoDB.Conversation" : participates
    User ||--o{ "MongoDB.Message" : sends
    User ||--o{ "MongoDB.Call" : participates
````

## Database Integration Points

### PostgreSQL to MongoDB References

- User IDs from PostgreSQL are used in MongoDB collections (participants, sender_id, etc.)
- Content moderation results from MongoDB are synced to PostgreSQL ModeratedContent table
- User roles and permissions from PostgreSQL control access in MongoDB operations

### MongoDB to PostgreSQL References

- Chat metrics and statistics are periodically synchronized to PostgreSQL for reporting
- Message moderation results update user warning counts in PostgreSQL
- Call logs are summarized in PostgreSQL for user activity tracking
