# Task 2: Calculator App (OIBSIP)

A modern, minimal Android Calculator application built with **Java & XML** in Android Studio as part of the **Oasis Infobyte (OIBSIP) Android Development Internship**.

## Features

- **Clean Two-Tone Pastel UI:** Unique lavender/purple color palette with squircle-shaped buttons and a bottom-aligned keypad.
- **Light & Dark Theme Toggle:** Switch seamlessly between pastel light mode and deep dark mode.
- **Scientific Functions Dropdown (`ƒ(x) Sci ▾`):** Quick access to `sin`, `cos`, `tan`, `log`, `ln`, `√`, `π`, `e`, `^`, `!`, fractions, and sign toggle without cluttering the keypad.
- **Finance Tools Dropdown (`₹ Finance`):** Built-in dialogs for **Simple Interest (SI)**, **Compound Interest (CI)**, and **GST Calculation**.
- **Slow-Motion Wave Animation:** Custom animated `WaveView` that triggers smoothly on pressing `=`.
- **Clean Result Flow:** Displays the answer strictly when `=` is pressed (no live clutter) and clears the entire screen including history on `AC`.

## Tech Stack

- **Language:** Java
- **UI:** XML (`LinearLayout` + custom drawable `bg_btn_unique.xml` + custom `WaveView`)
- **IDE:** Android Studio

## Project Structure

- `app/src/main/java/com/example/calculator/MainActivity.java` – Core calculator logic, expression parser, dropdowns, finance dialogs, and theme switching.
- `app/src/main/java/com/example/calculator/WaveView.java` – Custom slow-motion wave animation view.
- `app/src/main/res/layout/activity_main.xml` – Responsive mobile-friendly layout with status-bar padding.
- `app/src/main/res/drawable/bg_btn_unique.xml` – Squircle button shape styling.

## How to Run

1. Switch to the `task2-calculator` branch and clone or download this project.
2. Open the folder in **Android Studio**.
3. Let Gradle sync complete.
4. Click **Run (▶)** on an emulator/device, or build an APK via `Build → Generate App Bundles or APKs → Generate APKs`.

---
**Internship:** Oasis Infobyte (OIBSIP) – Android Application Development  
**Task:** Task 2 – Calculator App
