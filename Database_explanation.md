# **Smart Campus: Database Design & Class Diagram Explanation**

This document outlines the database architecture and class diagram for the "Smart Campus" mobile application. The schema is highly normalized and divided into three logical domains: Security (RBAC), Auditing, and the Application Core, totaling 12 tables to fully support the app's features.

### **1. Role-Based Access Control (RBAC) System**

   To ensure secure and scoped access to the application, the system utilizes a standard 3-table RBAC architecture.

* **User Table:** The central authentication entity. It stores core credentials (username, password_hash, email) and timestamps (created_at). It is the root table that handles application entry points (login(), logout()).

* **Role Table:** A lookup table defining the immutable roles within the campus system (e.g., STUDENT, FACULTY, ADMIN).

* **UserRole Table:** A junction/mapping table that resolves the many-to-many relationship between Users and Roles. This allows a single user to hold multiple roles (e.g., a Faculty member who is also a System Admin or HOD) without duplicating data.

### **2. User Activity & Audit Logging**

   * **ActivityLog Table:** To comply with security, monitoring, and evaluation requirements, this table tracks all user behavior. It records the user_id, timestamps for session_start and session_end, the calculated duration_seconds (time spent on the app), the device_ip, and the specific action_performed (e.g., "Viewed Grades", "Booked Office Hour", "Geofenced Check-In"). This creates a complete, queryable audit trail of app usage.

### **3. Application Core**

   These 8 tables form the core domain of the Smart Campus app. They directly power the UI components, fragments, and features built into the Android application:

* **StudentProfile:** Powers the Smart Profile screen. It links back to the User table via a foreign key but holds student-specific academic data like enrollment_no, first_name, last_name, and admission_year. This table is queried to generate the student's Digital ID Card.

* **FacultyProfile:** Powers the Faculty Connect screen. It stores faculty-specific metadata like designation, cabin_no, and their dynamic current_status (e.g., "In Cabin", "In Lecture", "Unavailable").

* **Department:** A categorical organizational table that links Students, Faculty, and Courses together under specific academic branches (e.g., "Computer Science Engineering"). It also tracks the Head of Department (hod_id).

* **Course:** The central academic entity. Stores the course_name, credits value, semester, and links to the owning Department.

* **Attendance:** Powers the Dashboard Attendance Overview (the circular progress trackers). It acts as a bridge between StudentProfile and Course, tracking classes_attended versus total_classes. It includes a calculatePercentage() method to dynamically determine if a student is in a "Safe" or "Critical" zone.

* **AcademicRecord:** Powers the Academic Vault fragment. It stores the grade_obtained for a specific student in a specific course during a specific semester. This table is queried to run the calculateGPA() function and display the semester results.

* **ClassSchedule:** Powers the "Happening Now" widget on the Dashboard. It maps a Course and FacultyProfile to a room_no, day_of_week, and start_time/end_time. The app queries this table against the device's current time to display active classes.

* **OfficeHourBooking:** Drives the interactive feature of the Faculty Connect tab. It is a transactional table mapping a student_id to a faculty_id with a specific booking_time and a confirmation status (e.g., "Pending", "Approved").