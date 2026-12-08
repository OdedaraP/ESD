# Academic-ERP — Placement Student Application Module

Full-stack web application built with **Spring Boot 3 (Java 17)**, **React (Vite + Axios)**, and **MySQL 8** for the Enterprise Software Development (ESD) Mini Project.

---

## Architecture & Minimal File Layout

```text
.
├── pom.xml
├── src/main/
│   ├── java/com/iiitb/academicerp/placement/
│   │   ├── AcademicErpApplication.java
│   │   ├── config/SecurityConfig.java               # Google OAuth 2.0, OIDC/OAuth2 RBAC, CORS, JSON 401/403
│   │   ├── controller/
│   │   │   ├── AuthController.java                  # GET /api/auth/me
│   │   │   ├── StudentPlacementController.java      # ROLE_USER endpoints (profile, eligible offers, apply, CVs)
│   │   │   └── AdminPlacementController.java        # ROLE_ADMIN endpoints (all offers, all applications, CVs)
│   │   ├── service/PlacementService.java            # Dynamic CGPA, eligibility engine, @Transactional CV storage
│   │   ├── mapper/PlacementMapper.java              # Entity <-> DTO transformations
│   │   ├── dto/                                     # Request (@Valid) & Response DTOs
│   │   ├── entity/                                  # 10 JPA entities matching Academic-ERP UML schema
│   │   ├── repository/                              # Spring Data JPA repositories with JOIN FETCH queries
│   │   └── exception/                               # ApiException + @RestControllerAdvice GlobalExceptionHandler
│   └── resources/
│       ├── application.properties                   # MySQL, Multipart limits, Google OAuth & Admin placeholders
│       └── sql/
│           ├── create_academic_erp.sql              # 1. CREATE TABLE statements (no FKs/unique constraints)
│           ├── alter_academic_erp.sql               # 2. ALTER TABLE foreign keys & unique constraints
│           └── insert_academic_erp.sql              # 3. Seed data (domains, courses, grades, offers, filters)
└── frontend/
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── services/api.js                          # Axios instance (withCredentials: true) & API wrappers
        ├── components/                              # Navbar, LoginPage, StudentDashboard, ApplyModal, AdminDashboard
        └── App.jsx
```

---

## 1. Set Up Google OAuth 2.0 Credentials (Google Cloud Console)

You need **two separate Google email accounts** for demonstrating RBAC:
- **Student Account (`ROLE_USER`):** e.g., `your.student@gmail.com`
- **Admin Account (`ROLE_ADMIN`):** e.g., `your.admin@gmail.com`

### Steps in Google Cloud Console:
1. Go to [Google Cloud Console](https://console.cloud.google.com/) and create or select a project.
2. Navigate to **APIs & Services -> OAuth consent screen**:
   - Choose **External** user type and fill in App Name (`Academic-ERP Placement Portal`) and support emails.
   - Add scopes: `openid`, `.../auth/userinfo.email`, `.../auth/userinfo.profile`.
   - Under **Test users**, add **both** `[YOUR_STUDENT_EMAIL]` and `[YOUR_ADMIN_EMAIL]`.
3. Navigate to **APIs & Services -> Credentials -> Create Credentials -> OAuth client ID**:
   - Application type: **Web application**
   - **Authorized JavaScript origins:**
     - `http://localhost:5173`
     - `http://localhost:8080`
   - **Authorized redirect URIs:**
     - `http://localhost:8080/login/oauth2/code/google`
4. Copy the generated **Client ID** and **Client Secret**, then update `src/main/resources/application.properties`:
   ```properties
   spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
   spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
   app.admin.emails=your.admin@gmail.com
   ```
   *(You can also pass them as environment variables: `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `ADMIN_EMAILS`, `DB_USERNAME`, `DB_PASSWORD`.)*

---

## 2. Run the 3 MySQL Scripts in Order

1. Open `src/main/resources/sql/insert_academic_erp.sql` and replace `[YOUR_STUDENT_EMAIL]` with your **Student Google email** (e.g., `your.student@gmail.com`).
2. Execute the three SQL scripts **strictly in order**:

```powershell
mysql -u root -p -e "SOURCE src/main/resources/sql/create_academic_erp.sql"
mysql -u root -p -e "SOURCE src/main/resources/sql/alter_academic_erp.sql"
mysql -u root -p -e "SOURCE src/main/resources/sql/insert_academic_erp.sql"
```

### Seed Data Summary & Dynamic CGPA Verification
- **Student 1 (`MT2026001` — `[YOUR_STUDENT_EMAIL]`):**
  - **Domain:** `M.Tech CSE` (`2026`) | **Specialisation:** `AIML` (*Artificial Intelligence & Machine Learning*)
  - **Courses Taken (`Student_Courses`):**
    - `CS511` (4 credits) -> Grade `A` (`4.00`) = `16.00`
    - `CS512` (4 credits) -> Grade `A-` (`3.70`) = `14.80`
    - `CS513` (4 credits) -> Grade `B+` (`3.40`) = `13.60`
    - `CS514` (4 credits) -> Grade `A` (`4.00`) = `16.00`
    - `CS515` (2 credits) -> Grade `B+` (`3.40`) = `6.80`
  - **Dynamically Computed CGPA:** `67.20 / 18 = 3.73`
- **Seeded Placement Offers (5 total):**
  - **Offer #1 (Google India — Software Engineer - AI/ML):** Min CGPA `3.50`, Filter `M.Tech CSE | AIML, DS` -> **ELIGIBLE**
  - **Offer #2 (Microsoft IDC — SDE Cloud & AI):** Min CGPA `3.40`, Filter `M.Tech CSE | AIML, SYS` -> **ELIGIBLE**
  - **Offer #3 (Google India — Research Engineer - Applied ML):** Min CGPA `3.70`, Filter `M.Tech CSE | AIML` -> **ELIGIBLE**
  - **Offer #4 (Tower Research Capital — Quantitative Strategist):** Min CGPA `3.90`, Filter `M.Tech CSE | AIML` -> **INELIGIBLE** (`3.73 < 3.90` CGPA filter)
  - **Offer #5 (Texas Instruments — VLSI & Embedded SoC Engineer):** Min CGPA `3.20`, Filter `M.Tech ECE | VLSI` -> **INELIGIBLE** (Domain & Specialisation filter)

---

## 3. Start the Backend and Frontend

### Terminal 1 — Spring Boot Backend (`http://localhost:8080`)
```powershell
# Verify MySQL username/password in src/main/resources/application.properties first
mvn spring-boot:run
```

### Terminal 2 — React (Vite) Frontend (`http://localhost:5173`)
```powershell
cd frontend
npm install
npm run dev
```

Open **`http://localhost:5173`** in your browser.

---

## 4. Testing Guide — Happy Path & Exception Flows

All expected errors are intercepted by `GlobalExceptionHandler` (`@RestControllerAdvice`) and `SecurityConfig`, returning structured JSON responses (`ErrorResponseDTO`) and **never a 500 Internal Server Error**.

### A. Happy Path Flow
1. **Student Login (`ROLE_USER`):**
   - Click **Sign in with Google** and select `[YOUR_STUDENT_EMAIL]`.
   - Verify the top navbar shows **`NORMAL USER`**, your name, and email.
   - Verify the **Profile Summary Card** displays `MT2026001`, `M.Tech CSE`, `AIML`, **Computed CGPA `3.73`**, and the 5-course breakdown table.
   - Verify **Eligible Placement Offers** shows **only 3 offers** (Offers `#1`, `#2`, `#3`), hiding Offers `#4` and `#5`.
2. **Apply with CV Upload:**
   - Click **Apply Now** on Offer `#1`, select a `.pdf`, `.doc`, or `.docx` CV (<= 5 MB), optionally enter an *About* note, and click **Submit Application**.
   - Verify the file is saved under `uploads/cvs/`, the card badge changes to **`Applied ✓`**, and the **My Applications** tab lists the submission with status `PENDING` and a working CV download button.
3. **Admin Login (`ROLE_ADMIN`):**
   - Click **Sign Out**, then **Sign in with Google** (Google's account chooser opens automatically) and select `[YOUR_ADMIN_EMAIL]`.
   - Verify the navbar shows **`ADMIN`** and the **Placement Officer Dashboard** displays:
     - **All Student Applications** (including student details, dynamically computed CGPA `3.73`, and a working **Download CV** link).
     - **All Placement Offers** (all **5** offers, including Offers `#4` and `#5`).

### B. Exception Flows (Viva Demo Verification)

You can trigger exception flows either from the UI or directly from the browser DevTools Console (`F12 -> Console`) while signed in as the **Student (`ROLE_USER`)**:

1. **Invalid CV Format (`400 Bad Request`):**
   - In the Apply Modal, select a `.txt` or `.png` file (or send via `fetch`):
   ```javascript
   const fd = new FormData();
   fd.append('cv', new File(['test'], 'notes.txt', { type: 'text/plain' }));
   fetch('http://localhost:8080/api/student/placements/2/apply', { method: 'POST', body: fd, credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
2. **Missing CV File (`400 Bad Request`):**
   ```javascript
   fetch('http://localhost:8080/api/student/placements/2/apply', { method: 'POST', body: new FormData(), credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
3. **Ineligible Offer — CGPA Below Minimum (`400 Bad Request`):**
   - Offer `#4` requires `3.90` CGPA (student has `3.73`):
   ```javascript
   const fd = new FormData();
   fd.append('cv', new File(['%PDF-1.4'], 'cv.pdf', { type: 'application/pdf' }));
   fetch('http://localhost:8080/api/student/placements/4/apply', { method: 'POST', body: fd, credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
4. **Ineligible Offer — Domain / Specialisation Mismatch (`400 Bad Request`):**
   - Offer `#5` requires `M.Tech ECE | VLSI`:
   ```javascript
   const fd = new FormData();
   fd.append('cv', new File(['%PDF-1.4'], 'cv.pdf', { type: 'application/pdf' }));
   fetch('http://localhost:8080/api/student/placements/5/apply', { method: 'POST', body: fd, credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
5. **Duplicate Application (`409 Conflict`):**
   - Re-submit an application to Offer `#1` (already applied):
   ```javascript
   const fd = new FormData();
   fd.append('cv', new File(['%PDF-1.4'], 'cv.pdf', { type: 'application/pdf' }));
   fetch('http://localhost:8080/api/student/placements/1/apply', { method: 'POST', body: fd, credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
6. **Non-Existent Placement ID (`404 Not Found`):**
   ```javascript
   const fd = new FormData();
   fd.append('cv', new File(['%PDF-1.4'], 'cv.pdf', { type: 'application/pdf' }));
   fetch('http://localhost:8080/api/student/placements/999/apply', { method: 'POST', body: fd, credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
7. **RBAC Violation — Student Accessing Admin Endpoint (`403 Forbidden`):**
   ```javascript
   fetch('http://localhost:8080/api/admin/applications', { credentials: 'include' })
     .then(async r => console.log(r.status, await r.json()));
   ```
8. **Unregistered Student Google Account (`404 Not Found`):**
   - Sign in with a 3rd Google account that is neither in `app.admin.emails` nor in `Students`. The backend returns `404 Not Found` (`Unregistered student email`) and the Student Dashboard renders a clean alert card with Sign Out available.
9. **Unauthenticated Request (`401 Unauthorized`):**
   - Sign out and call `http://localhost:8080/api/student/profile` — returns `401 Unauthorized` JSON.

### Automated Integration Test Suite
Run all 10 integration tests (verifying SQL scripts, dynamic CGPA, eligibility rules, CV upload/download, OAuth RBAC, and all exception status codes):
```powershell
mvn test
```

---

## 5. Viva Reference — Where to Modify Features

| Modification / New Feature | Files to Update |
| :--- | :--- |
| Change CGPA formula or eligibility criteria (e.g., backlog check) | `PlacementService.java` (`computeAcademicSummary`, `evaluateIneligibilityReason`) |
| Add a new field to Application submission (e.g., GitHub URL) | `create_academic_erp.sql`, `PlacementStudent.java`, `ApplicationRequestDTO.java`, `ApplicationResponseDTO.java`, `PlacementMapper.java`, `PlacementService.java`, `ApplyModal.jsx` |
| Allow `.zip` or change max CV upload size | `application.properties` (`max-file-size`), `PlacementService.java` (`ALLOWED_EXTENSIONS`, `MAX_CV_SIZE_BYTES`), `ApplyModal.jsx` |
| Add a new role or Admin accept/reject action | `SecurityConfig.java`, `AdminPlacementController.java`, `PlacementService.java`, `frontend/src/services/api.js`, `AdminDashboard.jsx` |
