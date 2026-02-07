# Skylen Wellness Portal API

A Spring Boot Kotlin backend application for the Skylen Wellness internal portal, providing social media management, media uploads, scheduling, and notification capabilities.

## 📋 Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Local Setup](#local-setup)
- [Environment Variables](#environment-variables)
- [API Documentation](#api-documentation)
- [Meta Graph API Setup](#meta-graph-api-setup)
- [WhatsApp Business API Setup](#whatsapp-business-api-setup)
- [Gmail SMTP Setup](#gmail-smtp-setup)
- [Database](#database)

## ✨ Features

- **Authentication**: JWT-based authentication with hardcoded credentials
- **Media Management**: Upload and manage images, videos, and text content
- **Social Media Posting**: Post to Instagram and Facebook via Meta Graph API
- **Notifications**: Send WhatsApp messages and emails
- **Post Scheduling**: Schedule posts for specific dates/times with automatic execution
- **Post History**: Track all posts with status, platform, and timestamps

## 🔧 Prerequisites

- **Java 17+** (JDK 17 or higher)
- **Gradle 8.x** (included via wrapper)
- **PostgreSQL** (optional, for production - H2 is used for development)

## 🚀 Local Setup

### 1. Clone the Repository

```bash
git clone https://github.com/optimasquad/skylen-wellness-portal-api.git
cd skylen-wellness-portal-api
```

### 2. Configure Environment Variables

Create a `.env` file or set environment variables (see [Environment Variables](#environment-variables) section).

### 3. Build the Project

```bash
./gradlew build
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`.

### 5. Access H2 Console (Development)

Navigate to `http://localhost:8080/h2-console` with:
- JDBC URL: `jdbc:h2:file:./data/skylendb`
- Username: `sa`
- Password: (leave empty)

## 🔐 Environment Variables

| Variable | Description | Required | Default |
|----------|-------------|----------|---------|
| `JWT_SECRET` | Secret key for JWT token signing | No | Auto-generated |
| `META_ACCESS_TOKEN` | Meta Graph API access token | For social posting | - |
| `META_PAGE_ID` | Facebook Page ID | For Facebook posting | - |
| `META_INSTAGRAM_ACCOUNT_ID` | Instagram Business Account ID | For Instagram posting | - |
| `WHATSAPP_ACCESS_TOKEN` | WhatsApp Business API access token | For WhatsApp | - |
| `WHATSAPP_PHONE_NUMBER_ID` | WhatsApp Phone Number ID | For WhatsApp | - |
| `GMAIL_USERNAME` | Gmail email address | For email notifications | - |
| `GMAIL_APP_PASSWORD` | Gmail App Password | For email notifications | - |
| `UPLOAD_DIR` | Directory for uploaded files | No | `./uploads` |
| `DB_HOST` | PostgreSQL host (production) | Production only | `localhost` |
| `DB_PORT` | PostgreSQL port (production) | Production only | `5432` |
| `DB_NAME` | PostgreSQL database name | Production only | `skylendb` |
| `DB_USERNAME` | PostgreSQL username | Production only | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | Production only | - |

## 📚 API Documentation

### Authentication

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "skylen",
  "password": "skylenRocks@2026"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "username": "skylen"
  }
}
```

### Media Management

All endpoints require `Authorization: Bearer <token>` header.

#### Upload File (Image/Video)
```http
POST /api/media/upload
Content-Type: multipart/form-data

file: <binary>
```

#### Upload Text Content
```http
POST /api/media/upload/text
Content-Type: application/json

{
  "content": "Your text content here",
  "fileName": "optional-filename.txt"
}
```

#### List All Media
```http
GET /api/media
```

#### Get Media by ID
```http
GET /api/media/{id}
```

#### Delete Media
```http
DELETE /api/media/{id}
```

### Social Media Posting

#### Post to Social Media
```http
POST /api/social/post
Content-Type: application/json

{
  "content": "Your post content",
  "mediaId": 1,
  "platforms": ["INSTAGRAM", "FACEBOOK"]
}
```

### Notifications

#### Send WhatsApp Notification
```http
POST /api/notifications/whatsapp
Content-Type: application/json

{
  "phoneNumber": "+1234567890",
  "message": "Hello from Skylen Wellness!"
}
```

#### Send Email Notification
```http
POST /api/notifications/email
Content-Type: application/json

{
  "to": "recipient@example.com",
  "subject": "Email Subject",
  "body": "Email body content",
  "isHtml": false,
  "cc": ["cc@example.com"],
  "bcc": ["bcc@example.com"]
}
```

### Scheduling

#### Schedule a Post
```http
POST /api/schedule
Content-Type: application/json

{
  "content": "Scheduled post content",
  "mediaId": 1,
  "platforms": ["INSTAGRAM", "FACEBOOK"],
  "scheduledAt": "2026-02-15T10:00:00"
}
```

#### List All Scheduled Posts
```http
GET /api/schedule
```

#### List Pending Scheduled Posts
```http
GET /api/schedule/pending
```

#### Get Scheduled Post by ID
```http
GET /api/schedule/{id}
```

#### Cancel Scheduled Post
```http
DELETE /api/schedule/{id}
```

### Post History

#### Get All Post History
```http
GET /api/history
```

#### Filter by Platform
```http
GET /api/history?platform=INSTAGRAM
```

#### Filter by Status
```http
GET /api/history?status=SUCCESS
```

#### Filter by Date Range
```http
GET /api/history?startDate=2026-02-01T00:00:00&endDate=2026-02-28T23:59:59
```

#### Get History by Scheduled Post
```http
GET /api/history/scheduled/{scheduledPostId}
```

## 📱 Meta Graph API Setup

To post content to Facebook and Instagram, you need to set up Meta Graph API credentials.

### Step 1: Create a Meta Developer Account

1. Go to [Meta for Developers](https://developers.facebook.com/)
2. Click "Get Started" and log in with your Facebook account
3. Complete the developer account setup

### Step 2: Create an App

1. Go to [My Apps](https://developers.facebook.com/apps/)
2. Click "Create App"
3. Select "Business" as the app type
4. Fill in the app details and create the app

### Step 3: Add Facebook Login Product

1. In your app dashboard, click "Add Product"
2. Find "Facebook Login" and click "Set Up"
3. Configure your app settings

### Step 4: Get a Page Access Token

1. Go to [Graph API Explorer](https://developers.facebook.com/tools/explorer/)
2. Select your app from the dropdown
3. Click "Generate Access Token"
4. Select the following permissions:
   - `pages_show_list`
   - `pages_read_engagement`
   - `pages_manage_posts`
   - `instagram_basic`
   - `instagram_content_publish`
5. Complete the authorization flow
6. Exchange for a long-lived token (valid for 60 days)

### Step 5: Get Your Page ID

1. In Graph API Explorer, make a GET request to `/me/accounts`
2. Find your page in the response and copy the `id`

### Step 6: Get Instagram Business Account ID

1. Make a GET request to `/{page-id}?fields=instagram_business_account`
2. Copy the Instagram Business Account ID from the response

### Step 7: Configure Environment Variables

```bash
export META_ACCESS_TOKEN="your-page-access-token"
export META_PAGE_ID="your-page-id"
export META_INSTAGRAM_ACCOUNT_ID="your-instagram-business-account-id"
```

### Important Notes

- Instagram posts **require media** (image or video)
- The media must be hosted on a **publicly accessible URL**
- Access tokens expire - implement token refresh for production
- For production, use the [System User Access Token](https://developers.facebook.com/docs/marketing-api/system-users/)

## 💬 WhatsApp Business API Setup

### Step 1: Set Up WhatsApp Business Account

1. Go to [Meta for Developers](https://developers.facebook.com/)
2. Navigate to your app or create a new one
3. Add the "WhatsApp" product to your app

### Step 2: Configure WhatsApp Business

1. In the WhatsApp section, click "Start using the API"
2. Set up your WhatsApp Business Account
3. Add a phone number (you can use the test number provided)

### Step 3: Get API Credentials

1. In WhatsApp settings, go to "API Setup"
2. Copy your **Temporary Access Token** (for testing)
3. Copy your **Phone Number ID**

### Step 4: Configure Environment Variables

```bash
export WHATSAPP_ACCESS_TOKEN="your-whatsapp-access-token"
export WHATSAPP_PHONE_NUMBER_ID="your-phone-number-id"
```

### Step 5: Set Up Message Templates (Production)

For production use, you need to:

1. Create and submit message templates for approval
2. Use template messages for initiating conversations
3. Free-form messages can only be sent within 24-hour window

### Important Notes

- The test number can only send messages to verified numbers
- Production requires business verification
- Message templates must be approved before use
- WhatsApp has rate limits and pricing considerations

## 📧 Gmail SMTP Setup

### Step 1: Enable 2-Factor Authentication

1. Go to [Google Account Security](https://myaccount.google.com/security)
2. Enable 2-Step Verification if not already enabled

### Step 2: Generate an App Password

1. Go to [App Passwords](https://myaccount.google.com/apppasswords)
2. Select "Mail" as the app
3. Select "Other (Custom name)" as the device
4. Enter "Skylen Wellness Portal" as the name
5. Click "Generate"
6. Copy the 16-character password (remove spaces)

### Step 3: Configure Environment Variables

```bash
export GMAIL_USERNAME="your-email@gmail.com"
export GMAIL_APP_PASSWORD="your-16-char-app-password"
```

### Important Notes

- Never use your actual Gmail password
- App passwords are specific to each application
- If you disable 2FA, app passwords will stop working
- For high-volume sending, consider using Gmail API or a dedicated email service

## 🗄️ Database

### Development (H2)

By default, the application uses H2 database stored in `./data/skylendb`.

### Production (PostgreSQL)

For production, activate the `prod` profile and configure PostgreSQL:

```bash
# Set environment variables
export DB_HOST=your-postgres-host
export DB_PORT=5432
export DB_NAME=skylendb
export DB_USERNAME=your-username
export DB_PASSWORD=your-password

# Run with prod profile
./gradlew bootRun --args='--spring.profiles.active=prod'
```

### Entities

- **Media**: Stores uploaded files metadata
- **ScheduledPost**: Stores scheduled posts with their execution status
- **PostHistory**: Logs all posts with platform, status, and timestamps

## 📝 License

This project is proprietary software for Skylen Wellness.

## 🤝 Support

For support, please contact the development team.
