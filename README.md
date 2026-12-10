# TrainerLink

TrainerLink is an Android application that links personal trainers to their clients. Trainers design exercise programs and share them with clients. The clients check their assigned workouts and mark exercises as done. Both sides are synced via a common cloud database.

Project Outline and design screens: https://github.com/Alialsulaiti150/TrainerLink/wiki/Project-Outline

## The Problem

Personal trainers should have an easy method to create workouts for every client and determine whether or not exercises are being performed. Clients require a location to view what their trainer has assigned and a place to mark off exercises when completed. TrainerLink combines both parties into one application, eliminating the need for a separate messaging app or paper logs.

## Features

### Trainer Features

- Become a trainer and get a special 6 character invite code.
- See a dashboard with total number of clients and total number of workouts.
- See the list of clients connected with name and email.
- Open a client detail screen displaying the client's name, email, connection status, workout count assigned and exercise completion status for each workout.
- Create a workout with a name, some notes, and one or more exercises, each with sets, reps and weight.
- Use a client picker to assign a workout to a connected client.
- Edit or remove workouts.
- See all workouts created in a list with pull-to-refresh.

### Client Features

- Sign up as a client and enter a trainer's invite code to link up.
- See a dashboard showing assigned workout count, completed exercise count and the latest workout.
- See all workout assignments in a list, refreshed by pulling.
- Open a workout and check off each exercise with a checkbox.
- Get a local notification when new workouts are assigned.
- Enable and disable the notifications in Settings.

## Tech Stack

- Java (all application code)
- API levels: compileSdk: release 37, targetSdk: 37, minSdk: 24 (Android 7.0)
- Gradle Kotlin DSL and version catalog (libs.versions.toml)
- ViewBinding for every layout
- Material Design Components 1.10.0 and a custom dark theme (black background, gold accents)
- Firebase Authentication for login and registration
- Cloud Firestore for cloud data storage
- Room 2.6.1 for local SQLite caching
- LiveData and ViewModel from AndroidX Lifecycle 2.8.7
- RecyclerView, CardView, ConstraintLayout, SwipeRefreshLayout
- JUnit and Espresso are used for testing.

## How the App Works

### Roles

At registration users select a role: trainer or client. The role is stored in Firestore and determines what dashboard, navigation menu and features are displayed.

### Invite Code

The app creates a random 6-character alphanumeric invite code when the trainer registers, and saves it to the trainer's Firestore document. This code can be viewed and copied by the trainer from the Clients tab. The client types in the code on their dashboard to connect with that trainer. When connected, the client's trainerId is assigned to the trainer's UID.

### Data Sync

Cloud Firestore is the source of truth. The app has three collections: users, workouts, and exercises (which are a subcollection of each workout document). UserRepository and WorkoutRepository pull information from Firestore into Room on demand, instead of using real-time listeners. Room offers LiveData queries, which keep the UI up-to-date as the local data changes. The data is stored in Room, which means that the app can be used offline.

### Notifications

Notifications are local only. There is no push messaging server and no Firebase Cloud Messaging. When the client app syncs workouts from Firestore, the WorkoutRepository compares the synced workout IDs against a per-user set stored in SharedPreferences. Any workout ID not seen before triggers a local notification. If one new workout is found, the notification shows the workout name. If several are found, it shows the count. Notifications will only show when the client app is open or syncing. The app asks for the POST_NOTIFICATIONS permission when running on Android 13 and above. The user can also turn notifications off in the Settings screen.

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

Firestore security rules are located in the project root file, firestore.rules. Data can only be read or written by a signed in user. The user can only create their own user document. If the client's trainerId is the same as the trainer's UID, then a trainer can update a client's document. Only the trainer who created the workout, or the client to which it has been assigned, can read the workout. Workouts can only be created or deleted by the trainer. No user documents can be deleted from the app.

## Setup and Run

Requirements:

- Android Studio with the Android SDK installed
- JDK 21 (the JDK that comes with Android Studio works)
- An Android Emulator or physical device with Android 7.0 (API 24) or newer.
- A Firebase project that has authentication (email and password sign-in) and Cloud Firestore turned on.

Steps:

1. Clone the repository.
2. Open the project in Android Studio.
3. Create a Firebase project, download google-services.json from its console, and put it in the app/ directory.
4. In the Firebase console, turn on email/password authentication under Authentication.
5. Go to the Firebase console and create a Cloud Firestore database.
6. Publish the rules from firestore.rules to your Firestore database.
7. Sync Gradle and run app on emulator or device.

## Building the Debug APK

From the project root run the following command:

```
./gradlew assembleDebug
```

The produced APK will be found at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Testing Notes

These are the flows that have been tested on an Android Emulator:

- Trainer registration with invite code generation
- Client registration and linking to a trainer via invite code
- Trainer setting up a workout that has several exercises and assigning it to a client.
- Trainer deleting a workout
- Client views assigned workouts and marks exercises as completed
- A trainer can view the detail of a client and their workout count and exercise progress.
- When a new workout is assigned to a client, a local notification will appear.
- Notification toggle in Settings preventing notifications
- Access to previously synced data offline.
- Password reset by email
- Logout returning to the login screen

## Author

This is a project from Ali Al Sulaiti, COM 437 Mobile Application Development, Saint Leo University.