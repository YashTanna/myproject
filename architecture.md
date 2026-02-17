# 🏗️ Architecture Overview — Leave Management System

## 1. Project Summary

The **Leave Management System** is a full-stack application with a **React Native** mobile frontend and a **Spring Boot** backend. It enables organizations to manage employee leave requests, approvals, attendance, salary slips, and monthly reporting through a role-based workflow.

This document focuses on the **frontend** architecture (`Frontend/`).

---

## 2. Tech Stack

| Concern            | Technology                                                  |
| ------------------ | ----------------------------------------------------------- |
| **Framework**      | React Native 0.83                                           |
| **Language**       | JavaScript (JSX)                                            |
| **Navigation**     | React Navigation v7 (Native Stack, Drawer, Bottom Tabs)     |
| **State Mgmt**     | React Context API (`AuthContext`)                            |
| **HTTP Client**    | Axios (with request/response interceptors)                  |
| **Auth**           | JWT — decoded client-side, stored in `AsyncStorage`         |
| **Storage**        | `@react-native-async-storage/async-storage`                 |
| **Icons**          | `react-native-vector-icons` (MaterialIcons)                 |
| **PDF / Print**    | `react-native-print`, `react-native-html-to-pdf`            |
| **Sharing**        | `react-native-share`                                        |
| **Date Picker**    | `@react-native-community/datetimepicker`                    |
| **Animations**     | `react-native-reanimated`                                   |
| **Testing**        | Jest, React Test Renderer                                   |

---

## 3. High-Level Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     React Native App                    │
│                                                         │
│  ┌───────────────────────────────────────────────────┐  │
│  │                  AuthProvider                      │  │
│  │          (Context API — global auth state)         │  │
│  │  ┌─────────────────────────────────────────────┐  │  │
│  │  │          NavigationContainer                 │  │  │
│  │  │                                              │  │  │
│  │  │   ┌──────────┐  ┌───────────────────────┐   │  │  │
│  │  │   │ AuthStack│  │  Role-Based Stacks    │   │  │  │
│  │  │   │ (Login)  │  │  ┌─────────────────┐  │   │  │  │
│  │  │   └──────────┘  │  │ DrawerNavigator │  │   │  │  │
│  │  │                 │  │  ┌────────────┐  │  │   │  │  │
│  │  │                 │  │  │TabNavigator│  │  │   │  │  │
│  │  │                 │  │  │ (Screens)  │  │  │   │  │  │
│  │  │                 │  │  └────────────┘  │  │   │  │  │
│  │  │                 │  └─────────────────┘  │   │  │  │
│  │  │                 └───────────────────────┘   │  │  │
│  │  └─────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────┘  │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  API Layer   │  │   Helpers    │  │  Components  │  │
│  │ (Axios +     │  │ (logout,     │  │ (LeaveBalance│  │
│  │  apiClient)  │  │  navigation) │  │  Cards, etc) │  │
│  └──────┬───────┘  └──────────────┘  └──────────────┘  │
│         │                                               │
└─────────┼───────────────────────────────────────────────┘
          │ HTTP (REST)
          ▼
┌─────────────────────┐
│  Spring Boot Backend │
│  (Port 8080)         │
│  - JWT Auth          │
│  - MySQL Database    │
└─────────────────────┘
```

---

## 4. Directory Structure

```
Frontend/
├── src/
│   ├── App.jsx                          # Root component — auth check + role routing
│   │
│   ├── api/
│   │   ├── apiClient.jsx                # Axios instance with interceptors
│   │   └── api.js                       # All API endpoint functions
│   │
│   ├── auth/
│   │   └── AuthContext.jsx              # Global auth state (login, logout, roles, JWT)
│   │
│   ├── components/
│   │   ├── LeaveBalance.jsx             # Leave balance summary component
│   │   ├── LeaveBalanceCard.jsx         # Individual leave type balance card
│   │   ├── LeaveRequestCard.jsx         # Single leave request display card
│   │   └── LeaveRequestList.jsx         # Scrollable list of leave requests
│   │
│   ├── DrawerNavigator/
│   │   ├── Admindrawernavigator.jsx     # Drawer nav for Admin role
│   │   ├── EmployeeDrawerNavigator.jsx  # Drawer nav for Employee role
│   │   ├── HODDrawerNavigator.jsx       # Drawer nav for HOD role
│   │   ├── HRDrawerNavigator.jsx        # Drawer nav for HR role
│   │   └── Customdrawercontent.jsx      # Shared custom drawer UI
│   │
│   ├── TabNavigator/
│   │   ├── AdminTabNavigator.jsx        # Bottom tabs for Admin
│   │   ├── EmployeeTabNavigator.jsx     # Bottom tabs for Employee
│   │   ├── HODTabNavigator.jsx          # Bottom tabs for HOD
│   │   └── HRTabNavigator.jsx           # Bottom tabs for HR
│   │
│   ├── screen/
│   │   ├── LoginScreen.jsx              # Email/password login
│   │   ├── HomeScreen.jsx               # Dashboard (balance + leave list)
│   │   ├── LeaveRequestScreen.jsx       # Create new leave request form
│   │   ├── LeaveApprovalScreen.jsx      # HOD/HR approval workflow
│   │   ├── ProfileScreen.jsx            # Employee profile view
│   │   ├── EditProfileScreen.jsx        # Edit profile form
│   │   ├── ChangePasswordScreen.jsx     # Change password form
│   │   ├── MonthlyReportScreen.jsx      # Monthly leave report with PDF export
│   │   ├── SalarySlipScreen.jsx         # View & print salary slips
│   │   ├── MarkAbsentScreen.jsx         # HR: mark employee absent
│   │   ├── SubordinatesListScreen.jsx   # View team members
│   │   ├── LogoutScreen.jsx             # Logout handler
│   │   └── Admin/
│   │       ├── AddEmployeeScreen.jsx    # Admin: add new employee
│   │       ├── EmployeeListScreen.jsx   # Admin: list all employees
│   │       └── EmployeeDetailScreen.jsx # Admin: employee detail view
│   │
│   └── helper/
│       ├── logoutHelper.js              # Global logout callback handler
│       └── NavigationRef.js             # Programmatic navigation ref
│
├── package.json
├── metro.config.js
├── jest.config.js
└── tsconfig.json
```

---

## 5. Authentication & Authorization

### 5.1 Authentication Flow

```
User enters credentials
        │
        ▼
  POST /public/login ──► Backend validates ──► Returns JWT + user data
        │
        ▼
  AuthContext.login(data)
    ├── Decode JWT (base-64)
    ├── Extract roles from token
    ├── Store full data in AsyncStorage (key: "data")
    └── Set isLoggedIn = true, roles, user state
        │
        ▼
  AppNavigator re-renders ──► Role-based stack shown
```

### 5.2 Session Restoration

On app launch, `AuthContext.restoreSession()`:
1. Reads `data` from `AsyncStorage`
2. Parses the JWT and checks the `exp` claim
3. If valid → restores session; if expired → clears storage and redirects to login

### 5.3 Token Injection

The Axios request interceptor in `apiClient.jsx`:
1. Reads `data` from `AsyncStorage` on every request
2. Parses the stored JSON to extract the `token`
3. Attaches it as `Authorization: Bearer <token>`

### 5.4 Automatic Logout

The Axios response interceptor:
- On **401 (non-login requests)** → calls `performLogout()` → resets navigation to Login
- On **401 (login requests)** → allows the login screen to handle the error

### 5.5 Role-Based Access Control (RBAC)

Four user roles determine the navigation stack shown:

| Role         | Navigation Stack | Key Capabilities                                         |
| ------------ | ---------------- | -------------------------------------------------------- |
| **ADMIN**    | `AdminStack`     | Manage employees, view details, all shared screens       |
| **HR**       | `HRStack`        | Approve leaves (after HOD), monthly reports, salary, mark absent |
| **HOD**      | `HODStack`       | Approve/partially approve/reject leaves for subordinates |
| **EMPLOYEE** | `EmployeeStack`  | Apply for leave, view balance, profile, salary slips     |

Role resolution priority in `App.jsx`:
```
ADMIN > HR > HOD > EMPLOYEE (default)
```

---

## 6. Navigation Architecture

The app uses a **3-tier navigation** pattern:

```
Native Stack Navigator (per role)
  └── Drawer Navigator (sidebar menu)
        └── Bottom Tab Navigator (main tabs)
              └── Individual Screens
```

### Stack Level (App.jsx)
Each role has a dedicated `Stack.Navigator` that wraps:
- A **Drawer Navigator** as the main entry screen
- Shared screens pushed on top: `AddLeave`, `ChangePassword`, `EditProfile`, `SubordinatesList`, `EmployeeDetail`

### Drawer Level (DrawerNavigator/)
- Provides a slide-out sidebar for each role
- Uses `Customdrawercontent.jsx` for shared drawer UI (user info, navigation items)
- Wraps the role-specific **Tab Navigator** as its primary screen

### Tab Level (TabNavigator/)
- Bottom tab bar with role-appropriate screens
- Example tabs for Employee: **Home**, **Apply Leave**, **Profile**
- Example tabs for HR: **Home**, **Approvals**, **Reports**, **Salary**, **Profile**

---

## 7. API Layer

### 7.1 API Client (`apiClient.jsx`)

A configured Axios instance:
- **Base URL**: `http://10.0.2.2:8080` (Android emulator → localhost)
- **Request interceptor**: Injects JWT token + Content-Type header
- **Response interceptor**: Handles 401 errors globally

### 7.2 API Functions (`api.js`)

All backend communication is centralized in a single file. Key endpoint groups:

| Domain          | Functions                                                    | Endpoints                                |
| --------------- | ------------------------------------------------------------ | ---------------------------------------- |
| **Auth**        | `loginApi`                                                   | `POST /public/login`                     |
| **Leaves**      | `getLeaveRequests`, `createLeaveRequest`, `cancelLeave`      | `GET/POST /leaves/*`                     |
| **Leave Balance**| `getLeaveBalance`                                           | `GET /leave-balance/show`                |
| **Approvals**   | `getPendingLeavesForHod`, `getPendingLeavesForHr`, `approveLeave` | `GET/POST /leaves/pending/*`, `/leaves/approve-*` |
| **Employees**   | `getAllEmployee`, `getAllManager`, `createEmployee`, `getEmployeeDetailById` | `GET/POST /employees/*`     |
| **Profile**     | `getProfile`, `editMyProfile`, `changePassword`              | `GET/PATCH /employees/*`                 |
| **Salary**      | `getSalarySlips`                                             | `GET /salary-slip/get`                   |
| **Reports**     | `getMonthlyReport`                                           | `GET /leaves/report`                     |
| **Attendance**  | `getEmployeesBasic`, `markAttendanceOverride`                | `GET /employees/basic`, `POST /attendance/override` |

---

## 8. Key Feature Flows

### 8.1 Leave Request Flow

```
Employee                    HOD                        HR
   │                         │                          │
   ├─ Submit leave ──────►   │                          │
   │  (type, dates, reason)  │                          │
   │                         │                          │
   │                    View pending ◄──────────────    │
   │                    leaves (HOD_PENDING)             │
   │                         │                          │
   │                    Approve / Partial /              │
   │                    Reject  ─────────────►          │
   │                         │              View pending │
   │                         │              (HOD_APPROVED)│
   │                         │                          │
   │                         │              Approve /    │
   │                         │              Reject       │
   │                         │                          │
   │  ◄─── Status updated (APPROVED / REJECTED) ──────│
```

**Leave statuses**: `HOD_PENDING` → `HOD_APPROVED` / `HOD_PARTIALLY_APPROVED` / `HOD_REJECTED` → `APPROVED` / `REJECTED` / `CANCELLED`

**Leave types**: `CL` (Casual), `SL` (Sick), `PL` (Paid), `LWP` (Leave Without Pay)

**Leave durations**: `FULL` (Full Day), `HALF` (Half Day)

### 8.2 Salary Slip Generation

- Employees view their salary slips organized by month
- Each slip shows: base salary, paid leave encashment, unpaid leave deductions, net salary
- Slips include associated leave requests for the period
- **PDF export** via `react-native-print` using HTML templates

### 8.3 Monthly Reporting (HR)

- HR can view leave summaries per employee for any month/year
- Supports search by name/department and sorting
- **PDF export** with aggregated stats (casual, sick, unpaid leaves)

### 8.4 Mark Absent (HR)

- HR can mark any employee as absent (full day or half day)
- Requires a reason and specific date
- Impacts salary calculation via the backend

---

## 9. State Management

The app uses **React Context API** as its sole global state mechanism:

### AuthContext (Global)
```
AuthContext
  ├── isLoggedIn: boolean
  ├── isLoading: boolean
  ├── roles: string[]         // e.g., ["HOD"], ["HR"], ["ADMIN"]
  ├── user: object             // Full user data from login response
  ├── login(data): function
  └── logout(): function
```

### Local State
All screen-level state is managed with `useState` and `useEffect` hooks. There is no Redux or other external state library — screens fetch their own data on mount or focus.

---

## 10. Reusable Components

| Component              | Purpose                                          |
| ---------------------- | ------------------------------------------------ |
| `LeaveBalance`         | Fetches and displays overall leave balance summary |
| `LeaveBalanceCard`     | Renders a single leave type's balance (CL, SL, PL, etc.) |
| `LeaveRequestCard`     | Displays a single leave request with status, dates, and actions |
| `LeaveRequestList`     | Paginated list of the current user's leave requests |
| `Customdrawercontent`  | Shared drawer sidebar with user info and nav links |

---

## 11. Backend Integration

The frontend communicates with a **Spring Boot** backend exposing RESTful APIs:

- **Base URL**: `http://10.0.2.2:8080` (maps to `localhost:8080` on Android emulator)
- **Authentication**: JWT tokens issued on login
- **Data format**: JSON
- **Pagination**: Backend returns paginated responses (`content`, `totalPages`, `number`, `last`) for approval lists

### Backend Tech Stack (Reference)
- Java + Spring Boot 3 + Spring Security
- JPA/Hibernate + MySQL (production) / H2 (testing)
- JWT-based authentication
- RESTful API design with centralized exception handling

---

## 12. Design Patterns & Conventions

| Pattern                      | Usage                                                    |
| ---------------------------- | -------------------------------------------------------- |
| **Context Provider**         | Global auth state wrapping the entire app                |
| **Interceptor Pattern**      | Axios request/response interceptors for auth token + error handling |
| **Role-Based Routing**       | Conditional navigation stacks based on user roles        |
| **Ref Forwarding**           | `useRef` + `forwardRef` for parent-triggered data refresh in HomeScreen |
| **Pull-to-Refresh**          | `RefreshControl` on scrollable screens                   |
| **Infinite Scroll**          | `onEndReached` pagination in LeaveApprovalScreen         |
| **Modal Pattern**            | Bottom-sheet modals for approval actions and absent marking |
| **PDF HTML Templates**       | Inline HTML generation for print/export functionality    |
| **Focus-Based Refetch**      | `useFocusEffect` to reload data when screen gains focus  |

---

## 13. Environment & Build

- **Node.js**: ≥ 20
- **Metro Bundler**: Default React Native bundler
- **Platforms**: Android and iOS
- **Environment Config**: `react-native-config` for backend URL configuration
- **Linting**: ESLint with React Native config
- **Formatting**: Prettier (2.8.8)
- **TypeScript**: `tsconfig.json` present but codebase is primarily JavaScript (JSX)

### Build Commands
```bash
cd Frontend
npm install          # Install dependencies
npm start            # Start Metro bundler
npm run android      # Build & run on Android
npm run ios          # Build & run on iOS
npm test             # Run Jest tests
npm run lint         # Run ESLint
```
