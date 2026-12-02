# SAROTECH FILES

Android file manager foundation and Core File Engine. Kotlin, Jetpack Compose, modular Gradle project.

## Included in this first build
- Android 10+ (minSdk 29)
- Modern Compose home/explorer UI with White Neomorphism-inspired surfaces
- Storage Access Framework folder picker (user-granted access, including removable storage where supported)
- MediaStore-backed image/video/audio browsing
- File and directory listing, create folder, rename, delete, copy, move
- Multi-select, sorting, search, file metadata, favorites-ready repository boundary
- Runtime media permissions for Android versions that require them
- GitHub Actions Android debug APK workflow

## Build
Open in Android Studio (JDK 17), or run:
```bash
gradle :app:assembleDebug
```
The GitHub Actions workflow installs Gradle and builds the APK. Download `SAROTECH-FILES-debug-apk` from the Actions run artifacts.

## Important Android storage behavior
Android scoped storage is enforced. The app does not silently access arbitrary private app directories or bypass Android permissions. Use "Choose folder" to grant access through SAF. Media browsing uses MediaStore and requests the relevant runtime permissions. SAF operations can be limited by the selected document provider (for example, some providers do not support atomic move or trash).

## Package
`com.sarotech.files`

## Next development milestones
Room persistence, operation queue with pause/resume, archive providers, network/cloud adapters, encrypted vault, localization (Hindi/English/Vagdi), theme editor and comprehensive instrumentation tests are separate subsequent milestones. This ZIP is the buildable Foundation + Core File Engine, not a claim that those later modules are already implemented.
