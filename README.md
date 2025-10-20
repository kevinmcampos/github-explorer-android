
[![CI](https://github.com/kevinmcampos/github-explorer-android/actions/workflows/ci.yml/badge.svg)](https://github.com/kevinmcampos/github-explorer-android/actions/workflows/ci.yml)
![API](https://img.shields.io/badge/API-26%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-blue?logo=kotlin)
![Compose](https://img.shields.io/badge/Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white)
![Apollo](https://img.shields.io/badge/Apollo-GraphQL-311C87?logo=apollographql&logoColor=white)
![ktlint](https://img.shields.io/badge/code%20style-ktlint-C71A36)

# GitHub Explorer 🔎

A modern Android app built with **Jetpack Compose**, **Apollo GraphQL**, **Room**, and **Koin**,
showcasing a **clean multi-module architecture** and **reactive data flow** and **offline-first design**.  

Explore trending GitHub repositories, view rich details and enjoy a smooth offline experience. All
powered by the **GitHub GraphQL API**.

<div align="center">
  <picture>
    <img src="docs/screenshot1.png" alt="Home - repository list" width="260"/>
  </picture>
  <picture>
    <img src="docs/screenshot2.png" alt="Repository detail" width="260"/>
  </picture>
  <picture>
    <img src="docs/screenshot3.png" alt="Filter & sort" width="260"/>
  </picture>
</div>

---

## Getting Started

### 1️⃣ Clone the repository

```bash
git clone git@github.com:kevinmcampos/github-explorer-android.git
```

### 2️⃣ Open in Android Studio
Open the cloned project folder.
Requires **Android Studio Ladybug** (or newer).

### 3️⃣ Set up your GitHub API Token
GitHub requires authentication for GraphQL queries.

Create a **Personal Access Token** (classic or fine-grained) with **read-only** access to public repositories. See the tutorial [here](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens).

In your project root, open or create a file named `local.properties`:

```properties
# gradle.properties
GITHUB_TOKEN=ghp_your_generated_token_here
```

## Features
- ✅ Browse trending GitHub repositories in a grid
- ✅ View repository details (stats, contributors, latest commits)
- ✅ Sort by stars, forks or last updated
- ✅ Offline-friendly caching with Paging 3 + Room

## Tech Stack
- UI with **Jetpack Compose** (Material 3, Paging Compose, Navigation Compose)
- Dependency injection with **Koin**
- Networking with **Apollo GraphQL**, **OkHttp**
- Persistence using **Room** library
- Images loading using **Coil** (memory + disk cache)
- **MVVM** + **Clean Architecture** for separation of concerns
- Testing with **JUnit**, **MockK**, **Turbine** (Flow), **Robolectric** (Room), and **Paparazzi** (Compose snapshots)
- Code style enforced with **ktlint** (`ktlint_official`), run in CI via **GitHub Actions**
- Build System using **Gradle Kotlin DSL** and **Version Catalogs**

## Project Structure
- `:app` - Application entry point, navigation, DI bootstrap
- `:feature:repos` - Repository list (grid view, sort/filter, paging)
- `:feature:repodetail` - Repository details screen
- `:domain` - Models and repository contracts (pure Kotlin)
- `:data` - Repository implementations, mediator
- `:remote:apollo` - GraphQL API integration
- `:local:room` - Room database + DAOs for caching
- `:core` - Shared platform code (components, theme, utils, resources)

## Architecture Overview

<div align="center">
  <picture>
    <img src="docs/diagram.png" alt="Architecture overview" width="520"/>
  </picture>
</div>

**Highlights**:
- Domain is plain Kotlin (models + contracts) with no project-module dependencies.
- `ApolloRemoteDataSource` handles all GraphQL communication.
- `RepoSummariesRemoteMediator` coordinates network + database for Paging.
- Room stores cached repositories and cursors for offline usage.
- Room and Apollo implementations details and models/entities cannot be leaked on other modules.
- Koin wires dependencies across all modules.
- Coil provides efficient avatar caching.

## ⚠️ Known Issues
- Cache freshness - Cache invalidation not yet implemented
- Offline and network errors UX - Offline and network errors share same visual state
- Rotation and different display sizes - The design is not yet responsive
