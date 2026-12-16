# CheckPoint

Local-first Android application for tracking ongoing activities and daily progress logs, built with Java and SQLite.

## Overview

CheckPoint allows users to register active tasks or goals, record daily progress entries with notes and optional comments, and manage each activity's lifecycle (`IN_PROGRESS`, `SUSPENDED`, `COMPLETED`).

## Architecture

- **`model`**: Domain entities and business rules (`ActivityStatus`, `ActivityItem`, `CheckPointEntry`), enforcing encapsulation and input validation.
- **`data`**: Local persistence layer powered by `SQLiteOpenHelper` (`CheckPointDbHelper`), structuring the `activities` and `checkpoint_entries` tables with referential integrity (`FOREIGN KEY ... ON DELETE CASCADE`).

## Running Tests

- **Local Unit Tests (`src/test`):** Run on the local JVM to verify domain rules, string normalization, and validation exceptions (`DomainModelTest`).
- **Instrumented Tests (`src/androidTest`):** Run on an Android device or emulator to verify SQLite schema creation and CRUD operations (`CheckPointDbHelperTest`).

## Roadmap

### v0.1 — Core Domain & Persistence (Current)
- [x] Domain entity modeling and input validation
- [x] Local SQLite schema and CRUD operations with progress history
- [x] Unit and instrumented test coverage for the data layer

### v0.2 — User Interface & Activity Creation (Current)
- [x] Activity list screen with `RecyclerView` and empty state handling
- [x] Create activity flow via Material dialog persisted to SQLite

### v0.3 — Lifecycle Management & Progress Logs
- [ ] Activity status filtering (`IN_PROGRESS`, `SUSPENDED`, `COMPLETED`)
- [ ] Update status, edit, and delete activity flows
- [ ] Progress entry logging and history view per activity