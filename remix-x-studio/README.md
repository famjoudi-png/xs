# X Studio Universal Content OS

![X Studio OS](https://img.shields.io/badge/Architecture-Decoupled_Headless_CMS-00E5FF?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-M3-4285F4?style=for-the-badge&logo=android)
![Persian First](https://img.shields.io/badge/Persian_RTL-Supported-FFB74D?style=for-the-badge)

**X Studio Universal Content OS** is an AI-native, Persian-first creative OS and Headless CMS Admin Engine designed for high-performance content generation, automation workflows, and multi-user collaboration.

---

## 🌟 Key Features & Architecture

### 1. Decoupled Headless CMS Portal (`/cms_admin_portal`)
- **Security Isolation**: The CMS admin interface is strictly decoupled from the end-user UI layer.
- **Security Access Gate**: Passkey token validation and custom claim role checks before granting admin privileges.
- **Portal Endpoint**: `https://cms-admin-decoupled.xstudio.io/v1/portal`

### 2. Cursor IDE Integration & Data Export Bundle
- **Direct Data Package API**: `https://cms-admin-decoupled.xstudio.io/api/v1/cursor-data-export.json`
- Generates unified JSON data snapshots containing all CMS schemas, automation workflows, template presets, and audit activity logs for instant import into Cursor IDE.

### 3. Firestore Realtime Collaboration Engine
- Broadcasts real-time editor presence (`CmsCollaborativeUserPresence`).
- Multi-user editing indicators with color-coded avatar chips and status badges.

### 4. Comprehensive CMS Toolkit
- **Interactive Schema Builder**: Custom fields, slug generators, and drag-and-drop workflow nodes.
- **Bulk Export & Contextual Toolbar**: Multi-module batch operations and unified JSON package downloads.
- **Interactive Guide & Keyboard Shortcuts**: Built-in interactive onboarding guide and `Ctrl+S`, `Ctrl+Z`, `Ctrl+F` shortcut bindings.
- **Activity Log Audit Trail**: Timestamped history tracking for all content operations.

---

## 🚀 GitHub & Cursor Setup Instructions

### 1. Cloning the Repository
```bash
git clone https://github.com/PejmanJoudi/x-studio-content-os.git
cd x-studio-content-os
```

### 2. Opening in Cursor IDE
- Open the project folder in **Cursor IDE**.
- Cursor will automatically detect `.cursorrules` and load the project context for AI assistance.
- Access the Cursor Data Export Package by calling `generateCursorDevelopmentDataPackageJson()` in `CmsViewModel` or downloading from the portal API endpoint.

### 3. Building & Running
- Open in Android Studio / Cursor with Android plugin.
- Sync Gradle dependencies (`./gradlew assembleDebug` or build via standard Gradle task).
- Run on Android emulator or streaming target.

---

## 🎨 Visual & Design System
- **Midnight Black Canvas**: `#0A0D14`
- **Deep Space Navy Surfaces**: `#101726`
- **Turquoise Primary**: `#00E5FF`
- **Copper Secondary**: `#FFB74D`
- **Success Green**: `#10B981`

---

## 📄 License
Copyright © 2026 X Studio. All rights reserved.
