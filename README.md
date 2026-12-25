# TaskFlow — To-Do List App (OIBSIP Task 3)

**TaskFlow** is a modern Android To-Do List application built with **Java & XML** as part of my Android Development Internship at **Oasis Infobyte (OIBSIP)**. Designed with a clean **Royal Emerald & Antique Gold** theme, it helps users organize daily tasks with priorities, categories, due dates, and real-time progress tracking.

---

## Features

- **Full CRUD Operations:** Add, edit, delete, and mark tasks as completed with strikethrough styling.
- **Priority & Category Tags:** Organize tasks with `High`, `Medium`, and `Low` priority badges alongside `Study`, `Work`, `Personal`, and `Health` categories.
- **Due Date Picker:** Pick deadlines directly using Android's `DatePickerDialog`.
- **Live Progress Card:** Automatically calculates and animates task completion percentage in real time.
- **Instant Search & Filters:** Real-time search bar with `All`, `Pending`, and `Done` filter tabs, plus a quick **Clear Done** button.
- **Local Data Persistence:** Saves tasks as JSON locally using `SharedPreferences` and `Gson` so data stays safe after closing the app.
- **Smooth UI Animations:** Subtle bounce/pop button feedback and fade/slide-in transitions for task cards.

---

## Tech Stack

- **Language:** Java
- **UI Design:** XML (Material Components, CardView, RecyclerView, CoordinatorLayout)
- **Local Storage:** SharedPreferences + Gson (`com.google.code.gson:gson:2.10.1`)
- **IDE:** Android Studio

---

## How to Run

1. Clone the repository and switch to the Task 3 branch:
   ```bash
   git clone -b task3-todolist [https://github.com/kolhevaibhavi22-a11y/OIBSIP.git](https://github.com/kolhevaibhavi22-a11y/OIBSIP.git)
