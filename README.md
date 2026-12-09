# ElectraCore (Kotlin Multiplatform)

Shared **Kotlin Multiplatform (KMP)** core library for the Electra mobile apps (iOS & Android), built with **Clean Architecture**, **SOLID / Dependency Inversion (DIP)**, and strict `explicitApi()` encapsulation.

## Core Bricks

- **Networking (REST + SSE)**: [Ktor 3](https://ktor.io/) (`ktor-client-core` in `commonMain`, `ktor-client-darwin` backed by Apple's `NSURLSession` in `iosMain`, `ktor-client-okhttp` in `androidMain`) with built-in Server-Sent Events (SSE) support for real-time updates (pricing, availability, charging session SoC).
- **JSON Serialization**: `kotlinx.serialization` (`ElectraJson`, resilient decoding).
- **Async & Real-Time Streams**: `kotlinx.coroutines` (`suspend`, `Flow`, `StateFlow`).
- **Swift Interop**: [Touchlab SKIE](https://skie.touchlab.co/) (automatically translates Kotlin `Flow`/`StateFlow` into Swift `AsyncSequence` and `sealed interface` into native Swift `enum`s).
- **Strict Encapsulation**: `explicitApi()` is enabled — only domain models, contracts, `ElectraNetworkConfig`, `ElectraError`, and `ElectraCoreSDK` are `public`. All Ktor, JSON, DTO, and `*Impl` classes are strictly `internal`.

## Project Structure

```text
ElectraCore/
├── AGENTS.md                                       # Always-on architectural guardrails
├── .agents/skills/electra-kmp-guardrails/SKILL.md  # On-demand KMP review & build checklist
├── gradle/libs.versions.toml                       # Centralized dependency versions
├── settings.gradle.kts                             # Repositories (Google Maven EU mirror + Central)
└── shared/
    ├── build.gradle.kts                            # iOS targets (arm64, simulatorArm64, x64) + XCFramework + SKIE
    └── src/
        ├── commonMain/kotlin/com/electra/core/
        │   ├── ElectraCoreSDK.kt                   # Public SDK facade
        │   ├── async/ElectraDispatcherProvider.kt  # internal coroutine dispatchers
        │   ├── network/                            # internal Ktor, SSE, JSON + public ElectraNetworkConfig
        │   └── result/ElectraError.kt              # public typed domain errors (Swift enum via SKIE)
        ├── androidMain/kotlin/com/electra/core/
        │   └── network/HttpClientEngineFactory.kt  # actual OkHttp engine (Android)
        ├── iosMain/kotlin/com/electra/core/
        │   └── network/HttpClientEngineFactory.kt  # actual Darwin (NSURLSession) engine (iOS)
        └── commonTest/kotlin/com/electra/core/
            └── network/ElectraJsonTest.kt          # Shared unit tests
```

## Prerequisites

- **macOS** with **Xcode** (16+)
- **JDK 17** (Android Studio's embedded JBR works out of the box at `/Applications/Android Studio.app/Contents/jbr/Contents/Home`)

## Build & Test

Run unit tests on the iOS Simulator and assemble the `XCFramework`:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"

# Run shared unit tests on Android & iOS Simulator
./gradlew :shared:testDebugUnitTest :shared:iosSimulatorArm64Test

# Build Android AAR (Debug & Release)
./gradlew :shared:assembleDebug :shared:assembleRelease

# Build iOS Debug XCFramework (development)
./gradlew :shared:assembleElectraCoreDebugXCFramework

# Build iOS Release XCFramework (distribution)
./gradlew :shared:assembleElectraCoreReleaseXCFramework
```

Generated artifacts:
- Android AAR: `shared/build/outputs/aar/shared-debug.aar` / `shared-release.aar`
- iOS Debug: `shared/build/XCFrameworks/debug/ElectraCore.xcframework`
- iOS Release: `shared/build/XCFrameworks/release/ElectraCore.xcframework`

---

## Integration in an iOS App (Step by Step)

### Option A — Direct integration in Xcode (Local Development)

1. Build the `XCFramework`:
   ```bash
   ./gradlew :shared:assembleElectraCoreDebugXCFramework
   ```
2. Open your iOS app project (e.g. `test1.xcodeproj`) in **Xcode**.
3. Select your app target → **General** → **Frameworks, Libraries, and Embedded Content** → click **`+`** → **Add Other… → Add Files…**.
4. Select `ElectraCore/shared/build/XCFrameworks/debug/ElectraCore.xcframework`.
5. Set **Embed** to **Do Not Embed** (since `isStatic = true` in `shared/build.gradle.kts`).

### Option B — Distribution via Swift Package Manager (SPM)

To distribute `ElectraCore` to iOS developers without requiring Gradle locally:

1. Build the Release `XCFramework` and zip it:
   ```bash
   ./gradlew :shared:assembleElectraCoreReleaseXCFramework
   cd shared/build/XCFrameworks/release
   zip -r ElectraCore.xcframework.zip ElectraCore.xcframework
   swift package compute-checksum ElectraCore.xcframework.zip
   ```
2. Upload `ElectraCore.xcframework.zip` to a GitHub Release (e.g. tag `1.0.0`).
3. Declare a `Package.swift` with `.binaryTarget(name: "ElectraCore", url: "<release-zip-url>", checksum: "<checksum>")`.
4. In Xcode: **File → Add Package Dependencies…** → paste the repository URL and select **Up to Next Major Version** (`1.0.0`).

---

## Usage in Swift (iOS)

```swift
import ElectraCore

let config = ElectraNetworkConfig(
    baseUrl: "https://api.example.com",
    enableLogging: true,
    requestTimeoutMillis: 30_000,
    connectTimeoutMillis: 15_000,
    sseReconnectionTimeSeconds: 3
)

let sdk = ElectraCoreSDK(config: config)

// When tearing down the SDK:
sdk.close()
```

### Architecture Boundary (iOS + KMP)

- **KMP = Data + Domain only (Native ViewModel)**: use for screens tied to OS lifecycle, system APIs/permissions, strict performance constraints (high-frequency updates, custom rendering), or security requirements where each OS should retain full control.
- **KMP = Data + Domain + Shared ViewModel (Native View only)**: use for standard backend-driven screens (search, filters, lists, details, forms), consuming `StateFlow` in Swift with `for await` thanks to SKIE.
