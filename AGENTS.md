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

## 2. Package-by-Feature & Open/Closed Principle (OCP)
- **Feature-first organization**: every feature lives in its own folder `features/<feature>/` containing `domain/`, `data/`, `presentation/` (when shared), and a self-contained `<FeatureName>Feature.kt` entry point.
- **`ElectraCoreSDK` stays closed for modification (OCP)**: never add feature-specific repositories, use cases, or ViewModels to `ElectraCoreSDK.kt`. Each `<FeatureName>Feature(sdk: ElectraCoreSDK)` wires its own dependencies internally using `sdk.httpClient`, `sdk.sseClient`, and `sdk.dispatchers`.

## 3. Clean Architecture & SOLID / DIP
- **Dependency Inversion (DIP)**: `domain/` defines interfaces; `data/` implements them. High-level modules never depend on concrete implementations.
- **Zero framework leakage in `domain/`**: files in `domain/` must never import `io.ktor.*`, `kotlinx.serialization.*`, or `com.electra.core.data.*`.
- **Single Responsibility (SRP)**: separate DTOs (`data/remote/dto/`), mappers (`data/mapper/`), data sources (`data/remote/`), repositories (`data/repository/`), and use cases (`domain/usecase/`).
- **Platform isolation**: use `expect`/`actual` only for genuine platform APIs (e.g., `Darwin` HTTP engine in `iosMain`); keep business logic 100% in `commonMain`.

## 4. KMP Boundary Guideline (Presentation vs Domain/Data)
- **Data + Domain only in KMP (native ViewModel)**: use when a screen is tied to OS lifecycle, system APIs/permissions, strict **performance** constraints (high-frequency UI updates, custom rendering), or **security** requirements (biometrics, secure storage, native payment sheets) where each OS must keep full control of state and threading.
- **Data + Domain + Shared ViewModel in KMP (native View only)**: use for standard backend-driven screens (search, filters, lists, details, forms) where UI state is a predictable state machine driven by domain use cases, exposing `StateFlow` / `sealed interface` via SKIE.

## 5. Build & Verification
- Always run Android & iOS tests and build artifacts after changes:
  ```bash
  JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :shared:testDebugUnitTest :shared:iosSimulatorArm64Test :shared:assembleDebug :shared:assembleElectraCoreDebugXCFramework
  ```
- Confirm `BUILD SUCCESSFUL` with **zero SKIE collision warnings** (any Ktor/framework warning indicates a public API leak).
