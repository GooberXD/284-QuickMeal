<div align="center">
  <img src="app/src/main/res/drawable/quickmeal_logo.png" width="300" height="300" alt="QuickMeal Logo" />
  <h1>QuickMeal</h1>
  <p>A digital cookbook and social platform for culinary inspiration.</p>

  [![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
  [![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
  [![Room](https://img.shields.io/badge/Database-Room_SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
  [![Material Design](https://img.shields.io/badge/UI-Material_Design-757575?style=for-the-badge&logo=material-design&logoColor=white)](https://material.io/)
</div>

---

### Introduction

QuickMeal is a comprehensive Android application designed for food enthusiasts and home cooks to discover, share, and manage recipes. Built with a focus on ease of use and community sharing, the application serves as a robust digital cookbook designed for modern mobile environments.

---

### Features

#### User Management
*   **Secure Authentication**: Robust registration and login system to protect user data and ensure private access to personalized content.
*   **Personalized Profiles**: Users can manage a profile including a biography, profile imagery, and categorized cuisine preferences.
*   **Pantry Management**: Maintain a list of currently available ingredients to streamline recipe discovery.

#### Recipe Discovery & Sharing
*   **Dynamic Dashboard**: A central hub to explore a curated feed of recipes shared by the global community.
*   **Recipe Posting**: Comprehensive creation suite allowing users to input:
    *   **Metadata**: Title, description, and visual assets.
    *   **Categorization**: Meal type (Breakfast, Lunch, Dinner) and Cuisine Style.
    *   **Details**: Detailed ingredient lists and estimated preparation time.
*   **Lifecycle Management**: Full control over user-submitted content, including detailed viewing and deletion options.

#### User Experience
*   **Modern UI**: Adheres to Material Design principles for a clean, professional, and intuitive interface.
*   **Fluid Motion**: Custom XML-based animations and transitions enhance the navigation experience between screens.
*   **Local Persistence**: Integrated local database ensures that recipe and profile data remain accessible even during intermittent connectivity.

---

### Technical Overview

#### Architecture
QuickMeal is implemented using the **Model-View-Presenter (MVP)** architectural pattern. This ensures a strict separation of concerns, facilitating easier testing and scalability:

| Component | Responsibility |
| :--- | :--- |
| **Model** | Manages data logic, business rules, and Room database communication. |
| **View** | Handles UI rendering and direct user interaction events. |
| **Presenter** | Acts as the logic intermediary; processes data from the Model and updates the View. |

#### Tech Stack
*   **Language**: Kotlin (utilizing Coroutines for asynchronous database operations).
*   **Persistence**: Room Persistence Library (SQLite abstraction layer).
*   **Layout**: ConstraintLayout for flat, performant UI hierarchies.
*   **Navigation**: Activity-based routing with custom transition animations.

---

### Project Structure

The project is organized by module to maintain the MVP integrity:

```text
app/src/main/java/.../
├── screens/             # MVP implementation (Login, Register, Dashboard)
│   ├── login/
│   ├── register/
│   └── recipes/
├── app/database/        # Room Database, Entities (User, Recipe), and DAOs
└── res/                 # UI Resources
    ├── layout/          # XML layouts
    ├── anim/            # Custom transition animations
    └── drawable/        # Graphical assets
