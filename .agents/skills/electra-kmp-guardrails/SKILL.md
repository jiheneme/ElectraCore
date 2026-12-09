---
name: electra-kmp-guardrails
description: >-
  Enforces Clean Architecture, SOLID principles, Dependency Inversion (DIP), and strict
  public/internal encapsulation in the ElectraCore Kotlin Multiplatform library.
  Use whenever adding, refactoring, or reviewing domain models, repositories, use cases,
  DTOs, Ktor/SSE clients, or shared ViewModels in ElectraCore.
---

# ElectraCore KMP Guardrails

Follow this checklist whenever adding or modifying Kotlin code in `ElectraCore`.

## 1. Package-by-Feature & Layer Structure

Organize every feature under `shared/src/commonMain/kotlin/com/electra/core/features/<feature>/` while keeping `ElectraCoreSDK` minimal and closed for modification (OCP):

```text
com/electra/core/
├── ElectraCoreSDK.kt                  # Public core infrastructure facade (NEVER add features here)
├── async/                             # internal ElectraDispatcherProvider
├── network/                           # internal Ktor, SSE, JSON (only ElectraNetworkConfig is public)
├── presentation/                      # public ElectraViewModel base class (scope + clear())
├── result/                            # public ElectraError (sealed interface)
└── features/
    └── <feature>/                     # e.g. stationsearch, chargingsession, billing
        ├── <Feature>Feature.kt        # public entry point taking ElectraCoreSDK (OCP)
        ├── domain/
        │   ├── model/                 # public pure Kotlin models (no @Serializable, no Ktor)
        │   ├── repository/            # public repository interfaces
        │   └── usecase/               # public use case interfaces + internal implementations
        ├── data/
        │   ├── remote/                # internal DTOs (@Serializable) + Ktor/SSE remote data sources
        │   ├── mapper/                # internal DTO -> Domain mappers
        │   └── repository/            # internal *RepositoryImpl implementing domain interfaces
        └── presentation/              # (optional, for shared-ViewModel features) public State + ViewModel
```

## 2. Visibility & DIP Checklist

Before considering any code change complete, verify every item:

1. **No framework types in `public` signatures**:
   - Never expose `io.ktor.client.HttpClient`, `HttpResponse`, `kotlinx.serialization.json.Json`, `KSerializer`, or `CoroutineDispatcher` in any `public` class, property, constructor, or function.
2. **Contracts are `public`, implementations are `internal`**:
   - Domain interfaces (`StationRepository`, `SearchStationsUseCase`) → `public`.
   - Implementations (`StationRepositoryImpl`, `SearchStationsUseCaseImpl`, `StationsRemoteDataSource`, DTOs, mappers) → `internal`.
3. **Host app cannot mutate internals**:
   - `ElectraCoreSDK` exposes only `public constructor(config: ElectraNetworkConfig)` and public domain contracts/factories.
   - Alternate constructors for dependency injection in tests must be `internal constructor(...)`.
4. **Domain layer purity**:
   - `domain/` must never import `io.ktor.*`, `kotlinx.serialization.*`, or `com.electra.core.data.*`.
5. **Swift / SKIE ergonomics**:
   - Prefer `sealed interface` for states and errors (SKIE translates them to native Swift `enum`s).
   - Expose real-time streams as `Flow<T>` or `StateFlow<T>` (SKIE translates them to Swift `AsyncSequence`).

## 3. Testing Requirements

- Every new mapper, repository, or use case must have unit tests in `shared/src/commonTest/`.
- Test repositories using `io.ktor.client.engine.mock.MockEngine` or fake `internal` data sources (enabled by DIP).

## 4. Mandatory Verification Command

Run the iOS simulator test suite and XCFramework assembly:

```bash
cd /Users/mejri_j/Documents/Electra/ElectraCore
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
  ./gradlew :shared:iosSimulatorArm64Test :shared:assembleElectraCoreDebugXCFramework
```

Confirm:
- All tests in `:shared:iosSimulatorArm64Test` pass.
- `:shared:assembleElectraCoreDebugXCFramework` succeeds with `BUILD SUCCESSFUL`.
- Zero SKIE name-collision warnings (if a Ktor/serialization warning appears, a framework type leaked into the `public` API and must be made `internal`).
