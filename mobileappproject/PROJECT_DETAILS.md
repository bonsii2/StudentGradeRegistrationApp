# Teacher Assistant Portal - Project Documentation

## 📌 Project Overview
The **Teacher Assistant Portal** is a sophisticated Android-based management system designed to help educators manage student profiles and academic performance efficiently. The application features a modern UI, secure authentication, and a robust local database to handle student data and marks.

---

## ✨ Key Features

### 🔐 1. Secure Authentication & RBAC
*   **Role-Based Access Control (RBAC)**: The app distinguishes between **ADMIN** and **TEACHER** roles.
    *   **Admin**: Full access, including adding new students to the database.
    *   **Teacher**: View-only access for student lists and the ability to view/manage marks.
*   **Password Reset**: A complete workflow for users to recover and update their passwords securely.
*   **Persistent Sessions**: Uses `SharedPreferences` to keep users logged in across app restarts.

### 👨‍🎓 2. Student Management
*   **Dynamic Student Registry**: Add new students with unique IDs (Roll Numbers).
*   **Quick Search**: Real-time filtering of student lists by name or ID.
*   **Visual Avatars**: Automatically generates colorful circular avatars with student initials for a premium look.

### 📝 3. Academic Records (Marks)
*   **Grading System**: Add marks for specific subjects to any student profile.
*   **Full CRUD Operations**: View, Edit, and Delete mark entries.
*   **Searchable Records**: Easily find specific marks using the integrated search bar.

### 🎨 4. Design & UX
*   **Modern Aesthetic**: Uses a vibrant Indigo-based professional color palette.
*   **Smooth Navigation**: Custom horizontal slide transitions between screens.
*   **Material Design 3**: High-end UI components including `CardViews`, `BottomNavigation`, and `FloatingActionButtons`.
*   **Responsive Layouts**: Optimized for various mobile screen sizes with bold, clear input fields.

---

## 🏗️ Technical Architecture

### 📊 Database Schema (SQLite)
The data is managed locally using the `DatabaseHelper` class with three primary tables:

1.  **`users`**:
    *   `username` (Unique)
    *   `password`
    *   `role` (ADMIN / TEACHER)

2.  **`students`**:
    *   `name`
    *   `roll_no` (Acting as the Student ID)

3.  **`marks`**:
    *   `student_name`
    *   `subject`
    *   `mark`
    *   `student_id` (Linked to `students` table)

### 📁 Project Structure (Codebase)
*   **Activities**:
    *   `LandingActivity`: The welcome entry point.
    *   `MainActivity`: Handles secure login logic.
    *   `ResetPasswordActivity`: Manages the password recovery process.
    *   `DashboardActivity`: Central hub for navigation.
    *   `AddMarkActivity`: Student registry and grading interface.
    *   `ViewMarksActivity`: Comprehensive list of academic records.
*   **Adapters & Models**:
    *   `StudentAdapter` & `MarksAdapter`: Custom RecyclerView adapters for smooth data rendering.
    *   `StudentModel` & `MarkModel`: Data objects for clean code architecture.

---

## 🚀 Getting Started

### Initial Credentials
By default, the system is seeded with:
*   **Admin**: `username: admin` | `password: 12345`
*   **Teacher**: `username: teacher` | `password: password`

### How to Run
1.  Open the project in **Android Studio**.
2.  Sync Project with Gradle Files.
3.  Deploy to an **Android Emulator** or **Physical Device** (Min SDK: 24).
4.  The custom **App Icon** (Indigo notebook with cap) will appear on your home screen.

---

## 🛠️ Technologies Used
*   **Language**: Java (JDK 11)
*   **UI Framework**: Android XML with Google Material Design
*   **Storage**: SQLite Browser Database
*   **Tools**: Gradle Build System, Android Jetpack Components
