# 🗳️ ECI E-Voting System
### Election Commission of India — Spring Boot + MySQL + Thymeleaf

---

## 📁 Project Structure

```
evoting/
├── pom.xml
└── src/main/
    ├── java/com/eci/evoting/
    │   ├── EvotingApplication.java         ← Main entry point
    │   ├── config/
    │   │   ├── SecurityConfig.java         ← Spring Security setup
    │   │   ├── DataInitializer.java        ← Creates ECI-ADMIN on startup
    │   │   └── AsyncConfig.java            ← Enables async email
    │   ├── model/
    │   │   ├── User.java                   ← Admin + Voter accounts
    │   │   ├── VoterRegistration.java      ← Voter signup applications
    │   │   ├── Election.java               ← Election entity
    │   │   ├── Constituency.java           ← Constituency per election
    │   │   ├── Nomination.java             ← Contestant applications
    │   │   ├── VotingToken.java            ← One-time voting tokens
    │   │   └── Vote.java                   ← Cast votes (anonymous)
    │   ├── repository/                     ← JPA repositories (7 files)
    │   ├── service/
    │   │   ├── CustomUserDetailsService.java
    │   │   ├── VoterRegistrationService.java
    │   │   ├── ElectionService.java
    │   │   ├── NominationService.java
    │   │   ├── VotingService.java
    │   │   ├── ResultService.java
    │   │   └── EmailService.java
    │   ├── controller/
    │   │   ├── AuthController.java         ← /login
    │   │   ├── PublicController.java       ← /register, /nominate
    │   │   ├── AdminController.java        ← /admin/**
    │   │   └── VoterController.java        ← /voter/**
    │   └── util/
    │       └── IdGenerator.java            ← Voter IDs, tokens, serials
    └── resources/
        ├── application.properties
        ├── static/css/main.css
        ├── static/js/main.js
        └── templates/
            ├── layout.html                 ← Shared navbar layout
            ├── auth/                       ← login, register, nominate
            ├── admin/                      ← All ECI admin pages
            └── voter/                      ← All voter-facing pages
```

---

## ⚙️ Prerequisites

| Tool        | Version   |
|-------------|-----------|
| Java        | 17+       |
| Maven       | 3.8+      |
| MySQL       | 8.0+      |
| SMTP Access | Gmail app password recommended |

---

## 🛠️ Setup Steps

### 1. Create MySQL Database

```sql
CREATE DATABASE evoting_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The tables are auto-created by Hibernate on first run (`ddl-auto=update`).

### 2. Configure application.properties

Open `src/main/resources/application.properties` and update:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/evoting_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

# Email (Gmail example)
spring.mail.username=your-gmail@gmail.com
spring.mail.password=your-16-char-app-password
```

> **Gmail App Password:** Go to Google Account → Security → 2-Step Verification → App Passwords → Generate one for "Mail".

### 3. Build & Run

```bash
# From the project root (where pom.xml is)
mvn clean spring-boot:run
```

Or build a JAR:
```bash
mvn clean package -DskipTests
java -jar target/evoting-1.0.0.jar
```

Open browser: **http://localhost:8080**

---

## 🔐 Default Login Credentials

On first startup, the `DataInitializer` automatically creates the ECI Admin:

| Field    | Value          |
|----------|----------------|
| User ID  | `ECI-ADMIN`    |
| Password | `Admin@1234`   |

> ⚠️ Change this password immediately in production!

---

## 📋 Complete Usage Workflow

### Step 1 — Voter Registration (Public)
1. Go to `/register`
2. Fill in personal details, Aadhaar number, address
3. Select your constituency (one only — cannot change later)
4. Submit → Status: **PENDING**

### Step 2 — ECI Reviews Voter Applications
1. Login as `ECI-ADMIN`
2. Go to **Registrations** → filter by **Pending**
3. Click **View** on any application
4. Review details → Click **Approve & Issue Voter ID** or **Reject**
5. On approval: Voter ID is generated and emailed, plus login credentials

### Step 3 — Create Election
1. ECI → **Elections** → **Create New Election**
2. Fill election name, type (LOK_SABHA / VIDHAN_SABHA), start/end datetime
3. After creation, go to election detail page
4. Add constituencies (name, state, type)
5. Change status to **NOMINATION_OPEN** to allow contestants to apply

### Step 4 — Nomination Filing (Public)
1. Go to `/nominate`
2. Select the election and constituency
3. Fill personal details and party info
4. Submit → Status: **PENDING**

### Step 5 — ECI Reviews Nominations
1. ECI → **Nominations** → filter by **Pending**
2. View each nomination, review manifesto
3. **Approve** → Serial number generated, email sent to contestant
4. **Reject** → Rejection reason emailed to contestant

### Step 6 — Issue Voting Tokens
1. ECI → **Elections** → click on an election
2. Ensure nomination period is closed
3. Click **Issue Voting Tokens to All Eligible Voters**
4. Each registered voter in each constituency receives a unique token (number + password) via email
5. Tokens are one-time use only

### Step 7 — Activate Election
1. ECI → Election detail page → Change status to **ACTIVE**
2. Voters can now see the election in their portal

### Step 8 — Voter Casts Vote
1. Voter logs in at `/login` with credentials from registration approval email
2. Dashboard shows active elections
3. Click **Go to My Constituency & Vote**
4. See list of approved candidates in their constituency
5. Click a candidate to select
6. Enter the **Token Number** and **Token Password** from the email
7. Click **Cast My Vote** → Confirm dialog
8. Vote is recorded, token is invalidated
9. Confirmation email with receipt hash sent to voter

### Step 9 — Declare Results
1. After election ends, ECI → **Results**
2. Click on the election → View live tally
3. Party-wise seats + constituency-wise winners shown
4. Click **Declare Results Publicly**
5. Voters can now see results at `/voter/results`

---

## 🔗 URL Reference

### Public (No Login)
| URL | Description |
|-----|-------------|
| `/login` | Login page |
| `/register` | Voter registration form |
| `/nominate` | Contestant nomination form |

### Admin (`/admin/**`)
| URL | Description |
|-----|-------------|
| `/admin/dashboard` | Stats overview |
| `/admin/registrations` | All voter applications |
| `/admin/registrations/{id}` | Review individual application |
| `/admin/elections` | List all elections |
| `/admin/elections/new` | Create election |
| `/admin/elections/{id}` | Manage election, add constituencies, issue tokens |
| `/admin/nominations` | All nomination applications |
| `/admin/nominations/{id}` | Review nomination |
| `/admin/results` | Results list |
| `/admin/results/{id}` | Detailed results + declare |

### Voter (`/voter/**`)
| URL | Description |
|-----|-------------|
| `/voter/dashboard` | Home with active elections |
| `/voter/profile` | Voter profile & ID |
| `/voter/elections/{id}` | View candidates + cast vote |
| `/voter/vote-success` | Confirmation page |
| `/voter/results` | Declared results list |
| `/voter/results/{id}` | Detailed election results |

---

## 🛡️ Security Features

- **Spring Security** with BCrypt password encoding
- **Role-based access**: ADMIN vs VOTER — strict URL separation
- **Session management**: max 1 concurrent session per user
- **One vote per election** enforced at DB level (unique constraint)
- **Token validation**: token must belong to voter, match election, not be used
- **Aadhaar/Email uniqueness** enforced at DB and service level
- **One constituency per voter** enforced during registration

---

## 📧 Email Events (Automatic)

| Event | Recipient | Content |
|-------|-----------|---------|
| Registration approved | Voter | Voter ID + login credentials |
| Registration rejected | Voter | Rejection reason |
| Nomination approved | Contestant | Serial number + confirmation |
| Nomination rejected | Contestant | Rejection reason |
| Token issued | Voter | Token number + password (confidential) |
| Vote cast | Voter | Receipt hash + candidate name |

---

## 🗃️ Database Tables (Auto-created)

| Table | Description |
|-------|-------------|
| `users` | ECI admin + voter accounts |
| `voter_registrations` | Registration applications |
| `elections` | Elections |
| `constituencies` | Constituencies per election |
| `nominations` | Contestant applications |
| `voting_tokens` | One-time voting tokens |
| `votes` | Cast votes (anonymous) |

---

## 🔮 Future Enhancements (Phase 2)

- Biometric face authentication for ECI login
- OTP-based two-factor authentication for voters
- PDF Voter ID card generation
- Party symbol image upload for nominations
- Real-time vote count dashboard with charts
- SMS notifications via Twilio
- Audit log for all ECI actions
- Docker deployment support

---

## 🐛 Troubleshooting

**Email not sending?**
- Check SMTP credentials in `application.properties`
- For Gmail: ensure "Less Secure Apps" is off and App Password is used
- Check server logs for `EmailService` errors

**DB connection error?**
- Ensure MySQL is running on port 3306
- Check username/password
- The database `evoting_db` is auto-created if it doesn't exist

**Login failing?**
- Default admin: `ECI-ADMIN` / `Admin@1234`
- Voter credentials are sent via email on registration approval

---

*Built with Spring Boot 3.2, Spring Security 6, Spring Data JPA, Thymeleaf, MySQL 8, Lombok*
