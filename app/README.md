# RecipeBox 🍳

## 1. Idea

RecipeBox is an Android application designed to help users organize and manage their personal recipes. Users can create their own recipes, browse saved recipes, search by name, filter by category, mark recipes as favorites and share recipes with others.

The application provides a simple and intuitive interface with light and dark theme support.

## 2. How It Works

RecipeBox allows users to manage their recipes through an intuitive Android interface. Users can add recipes by entering a name, category, preparation time, ingredients and instructions. Saved recipes are displayed on the home screen, where users can search and filter them. Selecting a recipe opens a detailed view, allowing the user to edit, delete, favorite or share it. All recipes are stored locally using Room Database, ensuring that data remains available after the application is closed or restarted. The application follows the MVVM architecture with a Repository layer to separate UI logic from data operations.

## 3. Architecture

The application follows the **MVVM (Model-View-ViewModel)** architecture combined with the Repository pattern.

- **Model:** Represents the recipe data.
- **DAO (Data Access Object):** Defines database operations.
- **Database:** Room database responsible for local persistence.
- **Repository:** Provides an abstraction layer between the ViewModel and the database.
- **ViewModel:** Handles UI-related data and communicates with the Repository.
- **Activities:** Provide the application's user interface and navigation.

### Architecture Overview

```text
Activity (UI)
     |
     v
 ViewModel
     |
     v
 Repository
     |
     v
   RecipeDao
     |
     v
 Room Database
```

## 4. User Flow

1. The user opens the application and views the saved recipes.
2. The user searches for recipes or filters them by category.
3. The user selects a recipe to view its details.
4. The user can add a new recipe.
5. The user can edit or delete an existing recipe.
6. The user can mark recipes as favorites.
7. The user can share a recipe using Android Share Intent.
8. The user can switch between light and dark themes.

## 5. Technologies

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Android SDK | Android application development |
| XML | User interface layouts |
| Room | Local database persistence |
| SQLite | Database engine |
| MVVM | Application architecture |
| Repository Pattern | Data abstraction |
| ViewModel | UI state and logic |
| Material Design | UI design |
| Android Share Intent | Sharing recipes |

## 6. Screenshots

Screenshots of the application will be available in the `docs/images/` directory.

### Home Screen

![Home Screen](docs/images/home.png)

### Recipe Details

![Recipe Details](docs/images/details.png)

### Add Recipe

![Add Recipe](docs/images/add_recipe.png)

### Dark Mode

![Dark Mode](docs/images/dark_mode.png)

## 7. How to Run

1. Clone the repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronize.
4. Start an Android emulator or connect an Android device.
5. Run the application.

## 8. Test Accounts

RecipeBox does not require registration or authentication. No test accounts are required.

## 9. APK

The release APK is available here:

[Download RecipeBox APK](apk/app-release.apk)

## 10. Project Requirements

- Minimum SDK: 24
- Language: Kotlin
- UI: XML Layouts
- Database: Room
- Architecture: MVVM + Repository

## 11. University Project

Developed as a university project for the **Mobile Applications** course at Plovdiv University "Paisii Hilendarski".
