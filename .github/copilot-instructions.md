# Project instructions

## Repository overview

- This is an Android demo repository for HUAWEI AR Engine. It contains two independent application modules:
  - `HwAREngineDemo/`: Java implementation.
  - `SampleCodeKotlin/`: Kotlin implementation.
- Keep changes isolated to the module being asked for unless the user explicitly requests parity across both implementations.
- The Java module uses package `com.huawei.arengine.demos.java.*` for feature code and `com.huawei.arengine.demos.common.*` for shared code.
- The Kotlin module uses feature packages under `com.huawei.arengine.demos.*` and separates code into `controller`, `service`, `view`, `pojo`, and `util` packages.
- This repository is a sample app, not a production library. Preserve its demo-oriented structure and names unless a refactor is explicitly requested.

## Build and validation

- Android SDK 31 and minimum SDK 26 are configured in `HwAREngineDemo/build.gradle` and `SampleCodeKotlin/build.gradle`.
- Use Java 8-compatible syntax in Java and Kotlin source (`sourceCompatibility` is 1.8).
- The repository has no Gradle wrapper. Prefer Android Studio's Gradle integration or a locally compatible Gradle/Android Gradle Plugin setup.
- For a module build from the repository root, use the module-specific Android tasks, for example:
  - `gradle :HwAREngineDemo:assembleDebug`
  - `gradle :SampleCodeKotlin:assembleDebug`
- Use the smallest relevant task. When changing both modules, assemble both modules.
- There is no substantial automated test suite in the repository. Report what was and was not validated; do not claim device behavior was tested unless it was run on a device or emulator.
- AR behavior requires an HUAWEI-compatible device, the HUAWEI AR Engine service, camera access, and the SDK-supported ABI. Do not report build success as proof of runtime AR behavior.

## Java conventions

- Preserve the existing Java style: 4-space indentation, descriptive `m`-prefixed fields, `static final` constants, and Javadoc for public types and methods.
- Retain Apache 2.0 license headers on new Java and Kotlin source files.
- Use existing helpers before introducing new utilities:
  - `BaseActivity` for Java AR session lifecycle.
  - `BaseRendererManager` for Java renderer/session integration.
  - `LogUtil` for Java and Kotlin logging.
- Use `ARSession`, `ARFrame`, `ARTrackable`, `ARHitResult`, `ARAnchor`, and related types from `com.huawei.hiar` rather than introducing ARCore APIs.
- Use `java.util.concurrent.ArrayBlockingQueue` for bounded touch-event handoff from UI code to the GL/render thread.
- Process only one queued event per frame unless a feature explicitly requires otherwise.
- Keep rendering work on the GLSurfaceView thread and UI/View changes on the UI thread.
- Guard GL frame operations with the existing try/catch and tracking-state patterns. Do not allow an uncaught render-thread exception to crash the demo.

## Kotlin conventions

- Follow the existing module architecture:
  - Activities own lifecycle and configuration.
  - Controllers own rendering and session integration.
  - Services perform feature-specific rendering or tracking work.
  - View binding is configured by `SampleCodeKotlin/build.gradle`.
- Use Kotlin's existing naming and null-safety patterns; avoid replacing established APIs with Java-style equivalents without a reason.
- For nullable AR objects or SDK calls, guard the value and return or log an error before dereferencing it.
- Preserve `LogUtil` usage and the feature's existing TAG convention.

## AR session and rendering rules

- Do not modify session resume/pause/destroy behavior casually. Follow the existing lifecycle:
  - Configure `ARSession` in `onResume`.
  - Resume it before each renderer update.
  - Pause the GLSurfaceView and session in `onPause`.
  - Stop and clear the session in `onDestroy`.
- Preserve camera permission, AR Engine availability, and service-update checks from the base/activity code.
- Use the correct tracking configuration for the feature, such as world tracking, world-body tracking, hand tracking, or augmented-image tracking.
- Do not detach or remove an anchor without also removing the corresponding Java `ColoredArAnchor`/Kotlin `ColoredArAnchor` entry.
- When changing hit testing, ensure hit results are ordered and filtered consistently with the existing feature. Add a null/unsupported-trackable guard before creating anchors.
- Cap the number of scene anchors and detach the oldest anchor before removing it, as in `HitResultDisplay` and `HitResultService`.
- Keep matrix arrays reused per rendering object and maintain the existing column-major/OpenGL matrix conventions.
- Preserve OpenGL ES 2.0 setup and shader resource handling unless the task explicitly changes rendering technology.

## Resources and manifests

- Register new Activities in the module's `src/main/AndroidManifest.xml` and add any required permissions there.
- Update feature resources in `res/layout`, `res/values`, and `res/drawable`/asset directories only when needed by the change.
- The modules share package name and resources within their own module, but do not assume Java and Kotlin resources are identical. Inspect both modules before cross-module edits.
- Do not change application IDs, SDK versions, ABI filters, or min/target SDK values unless the task explicitly includes dependency or compatibility updates.
- Keep camera-sensitive demos portrait-oriented unless the request explicitly changes orientation behavior.

## Change discipline

- Make surgical changes. Search for the Java and Kotlin counterparts before fixing a behavior that may exist in both modules.
- Reuse existing classes and helpers rather than adding duplicate utility code.
- Add or update tests only if a practical unit-test seam exists and the change fixes behavior that can be tested without a real AR device.
- Do not add external network calls, secrets, credentials, or analytics to demo features.
- Do not upgrade the Android Gradle Plugin, Kotlin, HUAWEI SDK, or AndroidX dependencies as an incidental change.
- Preserve existing public method names and demo APIs unless the task is a deliberate refactor.
