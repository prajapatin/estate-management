# Estate Management System

A comprehensive Estate Management System designed to streamline interactions between Residents, Estate Managers, and Staff (Plumbers, Electricians, etc.). The system features automated complaint assignment based on staff skills and availability, along with attendance and leave management.

## 🚀 Tech Stack

### Backend
- **Framework**: Java Spring Boot 3.5.0
- **Build Tool**: Gradle
- **Database**: MongoDB Atlas
- **Key Modules**: Spring Web, Spring Data JPA, Lombok

### Frontend
- **Framework**: Flutter 3.x
- **State Management**: Provider
- **Routing**: GoRouter
- **HTTP Client**: http package

## ✨ Key Features

- **Role-Based Access Control**:
  - **Manager**: View all complaints, manage staff availability, approve/reject leave.
  - **Resident**: Log complaints, view complaint status.
  - **Staff**: View assigned tasks, mark attendance, request leave.

- **Automated Complaint Assignment**:
  - Automatically assigns complaints to available staff matching the required skill (e.g., a "Leaky Faucet" complaint is auto-assigned to an available Plumber).

- **Attendance & Leave Management**:
  - Staff can mark daily attendance.
  - Leave requests are tracked and managed by the Manager.

## 🛠️ Setup & Installation

### Prerequisites
- Java 21+
- Flutter SDK
- Gradle (Wrapper included)

### 1. Backend Setup
The backend runs on port `8080`.

**Configuration:**
Create a `.env` file in `estate-backend/` with your MongoDB connection string:
```env
MONGO_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/<dbname>?appName=<ClusterName>
```

```bash
cd estate-backend
# Build the project
./gradlew build -x test

# Run the application
./gradlew bootRun
```

**Default Accounts (Pre-seeded):**
- **Manager**: `manager@estate.com` / `password`
- **Resident**: `resident@estate.com` / `password`
- **Plumber**: `plumber@estate.com` / `password`
- **Electrician**: `electrician@estate.com` / `password`

### 3. Running on Web
To run the application in your browser (Chrome):

```bash
flutter run -d chrome
```

*Note: Ensure `ApiConstants.baseUrl` is set to `http://localhost:8080/api` (default).*

### 4. Data Seeding
On the first run, if the database is empty, the application will automatically seed:
- **Users**: Manager, Resident, Plumber, Electrician.
- **Profiles**: Staff profiles with skills and availability.
- **Complaints**: Sample complaints (one assigned, one pending).
- **Attendance**: Present status for staff.
- **Leave Requests**: One pending leave request.

### 2. Frontend Setup
The frontend communicates with `http://localhost:8080`.
*Note: For Android Emulator, ensure `ApiConstants` uses `10.0.2.2`. For iOS/Web, use `localhost`.*

```bash
cd estate_frontend
# Install dependencies
flutter pub get

# Run the app
flutter run
```

## 📡 API Endpoints (Brief)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/login` | Authenticate user |
| GET | `/api/complaints` | Get all complaints |
| POST | `/api/complaints` | Create a new complaint (Auto-assigns staff) |
| POST | `/api/attendance` | Mark staff attendance |
| GET | `/api/staff/skills/{skill}` | Find available staff by skill |

## 📂 Project Structure

```
estate-management/
├── estate-backend/       # Spring Boot Backend
│   ├── src/main/java/com/estate/backend/
│   │   ├── controller/   # REST Controllers
│   │   ├── model/        # JPA Entities
│   │   ├── repository/   # Data Access
│   │   └── service/      # Business Logic (Auto-assignment here)
│   └── src/main/resources/application.properties
│
└── estate_frontend/      # Flutter Frontend
    ├── lib/
    │   ├── models/       # Dart Data Models
    │   ├── providers/    # State Management
    │   ├── screens/      # UI Screens (Auth, Dashboard)
    │   └── utils/        # Constants
    └── pubspec.yaml
```

## 🧪 Verification

A shell script is provided in `estate-backend` to quickly verify core backend flows:

```bash
cd estate-backend
./verify_backend.sh
```
