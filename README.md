# 🌱 FarMate – Farm Resource Management System

FarMate is a farm resource management system designed to help manage agricultural resources, employee requests, inventory, tasks, and farm reports. It provides a native Android application connected to a high-performance Deno backend server and PostgreSQL database.

The system allows employees to submit resource requests, record work activities, report field incidents, and view assigned tasks, while administrators can review requests, manage stock inventory, assign tasks, oversee employees, and analyze categorized reports.

---

## 📌 Project Overview

**FarMate** simplifies farm resource management by providing a centralized, mobile-first platform featuring offline persistent caching, photo evidence attachments, case-insensitive login authentication, and real-time status tracking.

### Main Features

- **Role-Based Login** – Authenticate Administrators and Farmers against Deno/PostgreSQL.
- **Resource Requests & Approval** – Submit, approve, decline with remarks, or delete requisitions.
- **Clear Actions** – One-tap clear for approved requests and employee request history.
- **Inventory Management** – Add, search, monitor, and delete stock items in PostgreSQL.
- **Task Management** – Assign tasks with priority levels, due dates, instructions, and status toggles.
- **Employee Management** – Add employees with account passwords, view profiles, toggle status, and delete accounts.
- **Reports & Analytics Hub** – Categorized reports (Low Stock, Daily Activities, Incidents) with photo evidence attachments and timestamps.
- **Offline Persistence** – Local SharedPreferences & Gson repositories ensuring data safety offline.

---

## 📂 Labeled Project Directory & File Index

### 1. 🔐 Authentication & Portal Module
- `main_ui.java` – **Role Selection Screen**: Launcher activity to choose between Admin and Farmer portals.
- `admin_login.java` – **Administrator Login**: Authenticates admin credentials.
- `employee_login.java` – **Farmer Login**: Authenticates worker credentials against PostgreSQL.
- `LoginRequest.java` / `LoginResponse.java` – **Login DTOs**: Payload and response data transfer objects.
- `activity_main.xml` / `activity_admin_login.xml` / `activity_employee_login.xml` – **Portal Layouts**.

### 2. 👑 Admin & Employee Management Module
- `Admin_dashboard.java` – **Admin Dashboard**: Metric counters, task manager entry, recent requests (latest 3), and clear approved action.
- `Employees.java` – **Employee List Activity**: Searchable RecyclerView list of farm staff.
- `AddEmployeeActivity.java` – **Add Employee Form**: Form to register staff with credentials and password.
- `EmployeeProfileActivity.java` – **Employee Profile Dashboard**: Profile view with status toggle and account deletion.
- `EmployeeAdapter.java` / `EmployeeModel.java` / `EmployeeRepository.java` – **Adapter, Model & Local Cache**.

### 3. 📦 Inventory Management Module
- `Inventory.java` – **Inventory Dashboard**: Monitors stock items, calculates low stock, supports live search and deletion.
- `ItemFormActivity.java` – **Add / Edit Stock Form**: Form sending new stock items to `POST /api/stock`.
- `InventoryAdapter.java` / `Item.java` / `InventoryItem.java` – **Adapter, DTO & Extended Item Models**.

### 4. 📋 Resource Requests Module
- `RequestActivity.java` – **Admin Requests Hub**: Approve, decline with remarks, or delete employee requisitions.
- `Employee_Request.java` – **Farmer Requests Hub**: Monitor requisitions and clear submitted request history.
- `request_form.java` – **Submit Request Form**: Form allowing workers to request farm supplies.
- `RequestAdapter.java` / `EmployeeRequestAdapter.java` / `ItemRequest1.java` / `StatusUpdateRequest.java` – **Adapters & DTOs**.

### 5. 📝 Task Management Module
- `TaskManagerActivity.java` – **Task Manager**: Admin task hub with metrics, search, priority badges, and status controls.
- `AddTaskActivity.java` – **Assign Task Form**: Form to assign tasks to workers with priority and DatePicker.
- `EmployeeTasksActivity.java` – **Worker Task View**: Farmer task view to check assignments and toggle status.
- `TaskAdapter.java` / `TaskModel.java` / `TaskRepository.java` – **Adapter, Model & Local Cache**.

### 6. 📊 Reports & Analytics Module
- `activities.java` – **Reports Dashboard**: Categorized reports (Low Stock, Daily Activities, Incidents) with photo thumbnails and delete actions.
- `EmployeeReportActivity.java` – **Submit Report Form**: Form allowing workers to attach photos and log date-times.
- `ReportModel.java` / `ReportRepository.java` – **Model & Local Repository**.

### 7. 🌐 Network & Backend Module
- `ApiService.java` – **Retrofit API Definition**: Specifies HTTP REST endpoints.
- `RetrofitClient.java` – **Retrofit Builder**: Configures base URL (`http://100.72.152.12:8000/`).
- `app/FarMateServer/server.ts` – **Deno TypeScript Server**: High-performance backend connecting to PostgreSQL (`farmate_db`).

---

## 🛠️ Technologies Used

### Android Application
- Java / Android SDK (Min API 24, Target API 37)
- Material Design 3 (M3)
- Retrofit 2 & Gson Serializer
- RecyclerView & SharedPreferences Persistent Caching

### Backend & Database
- Deno TypeScript Server (`server.ts`)
- PostgreSQL Database (`farmate_db`)
- `@db/postgres` Driver

---

## 🌐 Backend API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/login` | Authenticate admin or employee user. |
| POST | `/api/admin/employees` | Insert new employee account into PostgreSQL `users` table. |
| GET | `/api/stock` | Retrieve all inventory stock items. |
| POST | `/api/stock` | Add a new stock item to PostgreSQL database. |
| DELETE | `/api/stock/:id` | Delete a stock item from PostgreSQL database. |
| GET | `/api/admin/requests` | Retrieve all employee resource requests. |
| PATCH | `/api/admin/requests/:id/status` | Update request status (`APPROVED` / `DECLINED`). |
| DELETE | `/api/admin/requests/:id` | Delete a resource request from database. |
| DELETE | `/api/admin/requests/approved` | Clear all approved resource requests. |
| GET | `/api/employee/requests?employee_id=:id` | Retrieve requests for an employee. |
| DELETE | `/api/employee/requests/all` | Clear submitted requests for an employee. |
| POST | `/api/reports` | Submit a farm report payload. |

---

## 🚀 How to Run the Project

### 1. Run Deno Backend Server
```bash
cd app/FarMateServer
deno run -A server.ts
```

### 2. Run Android Application
1. Open project in **Android Studio**.
2. Sync Gradle dependencies (`BUILD SUCCESSFUL`).
3. Select an Emulator or connected Android device and tap **Run (`Shift + F10`)**.
