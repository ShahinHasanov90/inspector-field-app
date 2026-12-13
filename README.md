# Inspector Field App

Android application for compliance inspectors working on the port floor. Provides
an offline-first inspection workflow covering the daily queue, seal and HS code
scanning via the device camera, photo capture, findings entry, and final
outcome recording. Completed inspections sync to the backend when connectivity
is available.

## Platform

- Language: Kotlin 2.x
- UI: Jetpack Compose (Compose BOM)
- Architecture: MVVM with a single-activity, multi-screen navigation graph
- Persistence: Room (source of truth)
- Networking: Retrofit + OkHttp + Kotlinx Serialization
- DI: Hilt
- Camera: CameraX with ML Kit barcode scanning
- Background sync: WorkManager
- Concurrency: Kotlin Coroutines and Flow

## Feature map

- **Queue** — today's assigned inspections grouped by priority and status.
- **Inspection detail** — declaration reference, container, assigned zone,
  scheduled time. Inspector can start the task, attach findings, and mark the
  outcome (Cleared, Hold, Seized).
- **Scanner** — CameraX preview with `BarcodeAnalyzer` that decodes container
  seal numbers, HS codes, and URLs. Decoded value is returned to the caller
  screen via navigation result.
- **Findings editor** — free-text notes, finding type, optional HS code and
  quantity, optional photo captured through the scanner screen.
- **Offline-first** — Room holds every inspection and finding. `SyncWorker`
  uploads completed inspections when the device is online.

## Module layout

```
app/
  data/
    model/      domain entities
    local/      Room database + DAOs + entities
    remote/     Retrofit API + DTOs
    repository/ single source of truth facade
    sync/      WorkManager sync
  scanner/     ML Kit ImageAnalysis.Analyzer
  ui/
    queue/
    inspection/
    scanner/
    findings/
    navigation/
    theme/
  di/          Hilt modules
```

## Build

```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Minimum SDK 26, target SDK 34. Kotlin JVM target 17.

## Permissions

- `android.permission.CAMERA` — scanner and photo capture.
- `android.permission.INTERNET` — sync worker.
- `android.permission.ACCESS_NETWORK_STATE` — sync constraints.

## Offline strategy

The UI layer only ever reads from Room via `Flow`. Mutations (start, mark
cleared/held/seized, attach finding) write through the repository, which marks
the inspection row as `pendingSync = true`. `SyncWorker` runs on a network
constraint, pushes unsynced rows to the backend, and clears the flag on
success. A failed push is retried by WorkManager with exponential backoff.

## Testing

Unit tests in `app/src/test` cover:

- `QueueViewModel` loading and filtering behaviour.
- `InspectionRepository` start/complete flows and sync flag transitions.

Tests use a fake DAO and a fake remote API, so no Android runtime is needed.

## Configuration

The backend base URL is injected in `NetworkModule` and can be overridden at
build time via a `buildConfigField`. Default points at a local staging host.

## License

MIT.
