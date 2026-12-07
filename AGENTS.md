# ElectraCore KMP Rules

These guardrails are **always active** for every file added or modified inside `ElectraCore`.

## 1. Strict Visibility (`explicitApi()`)
- `explicitApi()` is enabled in `shared/build.gradle.kts` and must never be removed.
- **Public API (`public`)** is strictly limited to:
  - Domain models (`domain/model/`)
  - Domain contracts (`interface` in `domain/repository/` and `domain/usecase/`)
  - Shared ViewModels and UI state contracts (only when a feature explicitly uses the shared-ViewModel pattern)
  - `ElectraNetworkConfig`, `ElectraError`, and the `ElectraCoreSDK` facade
- **Internal (`internal`)** is mandatory for all implementation details:
  - Ktor (`HttpClient`, engines, plugins, `ElectraHttpClientFactory`, `KtorSseClient`)
  - Serialization (`ElectraJson`, `@Serializable` DTOs, mappers)
  - Coroutine dispatchers (`ElectraDispatcherProvider`)
  - All `*Impl` repository and data source implementations

## 2. Clean Architecture & SOLID / DIP
- **Dependency Inversion (DIP)**: `domain/` defines interfaces; `data/` implements them. High-level modules never depend on concrete implementations.
- **Zero framework leakage in `domain/`**: files in `domain/` must never import `io.ktor.*`, `kotlinx.serialization.*`, or `com.electra.core.data.*`.
- **Single Responsibility (SRP)**: separate DTOs (`data/remote/dto/`), mappers (`data/mapper/`), data sources (`data/remote/`), repositories (`data/repository/`), and use cases (`domain/usecase/`).
- **Platform isolation**: use `expect`/`actual` only for genuine platform APIs (e.g., `Darwin` HTTP engine in `iosMain`); keep business logic 100% in `commonMain`.

## 3. KMP Boundary Guideline (Presentation vs Domain/Data)
- **Data + Domain only in KMP (native ViewModel)**: use for screens tightly coupled to platform SDKs (Mapbox, CoreLocation, Apple Pay, system permissions).
- **Data + Domain + Shared ViewModel in KMP (native View only)**: use for pure state-machine screens driven by backend streams/data (SSE charging session, invoices, station details), exposing `StateFlow` / `sealed interface` via SKIE.

## 4. Build & Verification
- Always run Android & iOS tests and build artifacts after changes:
  ```bash
  JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :shared:testDebugUnitTest :shared:iosSimulatorArm64Test :shared:assembleDebug :shared:assembleElectraCoreDebugXCFramework
  ```
- Confirm `BUILD SUCCESSFUL` with **zero SKIE collision warnings** (any Ktor/framework warning indicates a public API leak).
