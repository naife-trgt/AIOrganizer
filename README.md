# AIOrganizer

An Android application that uses AI-assisted content analysis to help organize files into meaningful folders.

## Overview

AIOrganizer scans selected files, extracts readable content from supported document formats, and uses an AI classification flow to match files with existing folders or suggest a new folder structure.

## Screenshots

The following screenshots show the current Android application interface.

| Home | Create Folder |
|---|---|
| ![Home screen](docs/screenshots/01-home-screen.png) | ![Create folder dialog](docs/screenshots/02-create-folder.png) |

| File Sources | File Sources (continued) |
|---|---|
| ![File sources](docs/screenshots/03-file-sources.png) | ![File sources list](docs/screenshots/04-file-sources-list.png) |

## Features

- AI-assisted file classification using the OpenAI API
- Text extraction from PDF, TXT, DOCX, XLSX, and PPTX files
- Image text analysis using OCR (ML Kit)
- Folder matching and new-folder suggestions
- Local data persistence with Room
- File scanning and file-moving utilities
- Activity logging and notifications
- Android UI built with Kotlin and Jetpack Compose

## Tech Stack

- Kotlin
- Android Studio / Android SDK
- Jetpack Compose
- Retrofit and OkHttp
- Room Database
- ML Kit Text Recognition
- OpenAI API

## Security note

The original API credential was revoked and has been removed from this GitHub-ready copy. The API key value is intentionally left as `YOUR_API_KEY_HERE`. Do not commit real API keys or place production secrets in an Android client. For production use, route requests through a secure backend that stores the API key server-side.

## Setup

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Configure AI requests through a secure backend before running AI-powered features.
5. Build and run the app on an Android device or emulator.

> Note: AI-powered requests will not work until a valid, secure API configuration is provided.

## Project Structure

- `data/ai/` – file readers and AI classification logic
- `data/database/` – Room database setup
- `data/dao/` – database access objects
- `services/` – file scanning, matching, and moving services
- `ui/` – application screens and theme
- `navigation/` – app navigation

## Status

Developed as an Android application project. Features and setup instructions may evolve.
