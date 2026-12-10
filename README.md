# TrainerLink

TrainerLink is an Android app that connects personal trainers with their clients. Trainers create workout plans and assign them to clients. Clients view their assigned workouts and mark exercises as completed. Both sides stay in sync through a shared cloud database.

Project Outline and design screens:
https://github.com/Alialsulaiti150/TrainerLink/wiki/Project-Outline

## The Problem

Personal trainers need a simple way to build workouts for each client and track whether exercises are being done. Clients need a single place to see what their trainer assigned and to check off exercises as they finish them. TrainerLink puts both sides in one app without requiring a separate messaging platform or paper logs.

## Features

### Trainer Features

- Register as a trainer and receive a unique 6-character invite code.
- View a dashboard with total client count and total workout count.
- View a list of connected clients with name and email.
- Open a client detail screen that shows the client's name, email, connection status, assigned workout count, and exercise completion progress for each workout.
- Create workouts with a name, optional notes, and one or more exercises, each with sets, reps, and weight.
- Assign a workout to a connected client using a client picker.
- Edit or delete existing workouts.
- View all created workouts in a list with pull-to-refresh.

### Client Features

- Register as a client and enter a trainer's invite code to connect.
- View a dashboard with assigned workout count, completed exercise count, and the most recent workout.
- View all assigned workouts in a list with pull-to-refresh.
- Open a workout and mark individual exercises as completed using a checkbox.
- Receive a local notification when new workouts are assigned.
- Toggle notifications on or off in Settings.

## Tech Stack

- Java (all application code)
- Android SDK: compileSdk release 37, targetSdk 37, minSdk 24 (Android 7.0)
- Gradle Kotlin DSL with version catalog (libs.versions.toml)
- ViewBinding for all layouts
- Material Design Components 1.10.0 with a custom dark theme (black background, gold accents)
- Firebase Authentication for login and registration
- Cloud Firestore for cloud data storage
- Room 2.6.1 for local SQLite caching
- LiveData and ViewModel from AndroidX Lifecycle 2.8.7
- RecyclerView, CardView, ConstraintLayout, SwipeRefreshLayout
- JUnit and Espresso for testing

## How the App Works

### Roles

Users choose a role at registration: trainer or client. The role is stored in Firestore and determines which dashboard, navigation menu, and features are shown.

### Invite Code

When a trainer registers, the app generates a random 6-character alphanumeric invite code and stores it in the trainer's Firestore document. The trainer can view and copy this code from the Clients tab. A client enters the code on their dashboard to link to that trainer. Once linked, the client's trainerId field is set to the trainer's UID.

### Data Sync

Cloud Firestore is the source of truth. The app stores three collections: users, workouts, and exercises (exercises are a subcollection of each workout document). UserRepository and WorkoutRepository sync data from Firestore into Room on demand, using one-time get requests rather than real-time listeners. Room provides LiveData queries so the UI updates automatically when local data changes. Because Room caches the data, the app remains usable when offline.

### Notifications

Notifications are local only. There is no push messaging server and no Firebase Cloud Messaging. When the client app syncs workouts from Firestore, the WorkoutRepository compares the synced workout IDs against a per-user set stored in SharedPreferences. Any workout ID not previously seen triggers a local notification. If one new workout is found, the notification shows the workout name. If several are found, it shows the count. Notifications only appear while the client app is open or running a sync. On Android 13 and higher, the app requests the POST_NOTIFICATIONS permission at runtime. The user can also turn notifications off in the Settings screen.

## Project Structure

```
com.trainerlink.app
  activities/      SplashActivity, LoginActivity, RegisterActivity, MainActivity
  fragments/       TrainerDashboardFragment, ClientDashboardFragment,
                   WorkoutListFragment, WorkoutDetailFragment, CreateWorkoutFragment,
                   ClientListFragment, ClientDetailFragment, ClientPickerBottomSheet,
                   ProfileFragment, SettingsFragment
  adapters/        ClientAdapter, WorkoutAdapter, ExerciseAdapter,
                   ExerciseDetailAdapter, ClientWorkoutAdapter
  firebase/        AuthManager, FirestoreManager, UserRepository,
                   WorkoutRepository, OnSyncCompleteListener
  room/            AppDatabase
    dao/           UserDao, WorkoutDao, ExerciseDao
    entities/      UserEntity, WorkoutEntity, ExerciseEntity
  models/          User, Workout, Exercise
  utils/           Constants, NotificationHelper, ValidationUtils
```

## Security

Firestore security rules are defined in firestore.rules at the project root. Only signed-in users can read or write data. Users can only create their own user document. A trainer can update a client's document if the client's trainerId matches the trainer's UID. Workouts can only be read by the trainer who created them or the client they are assigned to. Only the trainer can create or delete workouts. User documents cannot be deleted through the app.

## Setup and Run

Requirements:

- Android Studio with Android SDK installed
- - JDK 21 (the JDK that comes with Android Studio works)
- An Android emulator or physical device running Android 7.0 (API 24) or higher
- A Firebase project with Authentication (email and password sign-in) and Cloud Firestore enabled

Steps:

1. Clone the repository.
2. Open the project in Android Studio.
3. In your Firebase project console, download google-services.json and place it in the app/ directory.
4. In the Firebase console, enable email and password authentication under Authentication.
5. In the Firebase console, create a Cloud Firestore database.
6. Publish the security rules from firestore.rules to your Firestore database.
7. Sync Gradle and run the app on an emulator or device.

## Building the Debug APK

Run the following command from the project root:

```
./gradlew assembleDebug
```

The output APK is located at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Testing Notes

The following flows were tested on an Android emulator:

- Trainer registration with invite code generation
- Client registration and linking to a trainer via invite code
- Trainer creating a workout with multiple exercises and assigning it to a client
- Trainer deleting a workout
- Client viewing assigned workouts and marking exercises as completed
- Trainer viewing client detail with workout count and exercise progress
- Local notification appearing when a new workout is assigned to a client
- Notification toggle in Settings preventing notifications
- Offline access to previously synced data
- Password reset via email
- Logout returning to the login screen

## Author

Ali Al Sulaiti, COM 437 Mobile Application Development, Saint Leo University.
