MobileApp - Ahmed's App
Mobile App Development - Assignment 2 and 3
SZABIST Islamabad (BS AI-5A)
Student: Syed Ahmed Ali Shah
Registration No: 24108256
Submitted to: Mr Muhammad Azhar

ABOUT
Ahmed's App is an Android application written in Java with XML layouts.
Assignment 2 provides the login, register and forgot password screens.
Assignment 3 extends the same app with a task dashboard that uses an
adapter, a data source, menus, tabs and a navigation drawer.

FEATURES

Assignment 2
- Login screen with validation:
  - Email is required and must be a valid email address.
  - Password is required and must be at least 6 characters.
- Register link opens the Register screen.
- Forgot Password link shows a message.

Assignment 3
- Custom RecyclerView adapter (TaskAdapter) displays the task list.
- Data source: local SQLite database (tasks.db), seeded with six
  sample tasks on first launch.
- Options menu (toolbar): Add Task, Clear Completed, Logout.
- Context menu: long-press a task to Edit or Delete it.
- Popup menu: three-dot button on a task to Mark Done/Pending or Share.
- Tab navigation: All, Pending and Completed (TabLayout + ViewPager2).
- Navigation drawer: All Tasks, Pending, Completed, Add Task,
  About and Logout.
- Floating button (+) to add a new task.
- Add and edit task dialog with a required title.

DATA SOURCE
Local SQLite database named tasks.db with one table, tasks:
  id          INTEGER, primary key, auto increment
  title       TEXT, required
  description TEXT
  done        INTEGER (0 = pending, 1 = completed)
Adding, editing, deleting and marking tasks done or pending are saved
to the database and remain after the app restarts.

NAVIGATION FLOW
Login screen
  -> Register screen (via "Register here" link, then back)
  -> Dashboard after successful login
       Dashboard tabs: All | Pending | Completed
       Navigation drawer: switches tabs, adds a task, shows About,
                          or logs out to the Login screen
       Toolbar options menu: Add Task, Clear Completed, Logout
       Task item: tap to view, long-press for Edit/Delete,
                  three-dot button for Mark Done/Pending/Share
       Floating + button: add a task

PROJECT STRUCTURE
app/src/main/java/com/example/myapp/
  MainActivity.java       Login screen
  RegisterActivity.java   Register screen
  DashboardActivity.java  Toolbar, tabs, drawer, options menu, dialogs
  TasksFragment.java      One tab page (list of tasks)
  TaskAdapter.java        Custom RecyclerView adapter with menus
  Task.java               Task data model
  DatabaseHelper.java     SQLite data source
app/src/main/res/
  layout/   activity_main, activity_register, activity_dashboard,
            fragment_tasks, item_task, dialog_task
  menu/     menu_options, menu_context, menu_popup, menu_drawer
  values/   themes.xml, strings_a3.xml
  drawable/ bg_card.xml

HOW TO RUN
1. Open the project in Android Studio and wait for Gradle sync.
2. Add the dependencies from build_gradle_dependencies.txt to
   app/build.gradle.kts, then click Sync Now.
3. Build > Clean Project, then Run on an emulator or device.
4. Log in with any valid email and a password of 6 or more characters.

REQUIREMENTS
- Android Studio (Ladybug or newer recommended)
- minSdk as set in the project (API 24 or higher)
- Material Components and AndroidX libraries (listed in build.gradle.kts)

GITHUB REPOSITORY
https://github.com/syedahmedalishah782/MobileApp
