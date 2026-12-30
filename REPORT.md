# Assignment Report: Problems Faced & Solutions

**Course:** CSC 4802 — Android Application Development  
**Topic:** Two-Screen Dog & Cat Image App (Retrofit, Hilt DI, Kotlin Coroutines, Lifecycle-Safe Resource Cleanup)

---

## 1. Missing Starter Project in Workspace
- **Problem:** The workspace directory (`d:\Android Ass 4`) was initially empty and did not contain the starter `MainActivity`, `Filter` class, or Gradle build configuration.
- **Solution:** Scaffolded a complete Android Gradle project (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, `DogCatApp`, XML layouts, and string/theme resources) configured with Hilt, Retrofit, OkHttp, ViewBinding, and Kotlin Coroutines.

## 2. Replacing `URL.openStream()` with Retrofit `@Streaming` & Preventing `ResponseBody` Leaks
- **Problem:** Raw `java.net.URL.openStream()` does not integrate with coroutine cancellation, lacks connection pooling/timeouts, and does not surface structured HTTP errors (such as `404` or `500` via `HttpException`). Additionally, Retrofit's `@Streaming` returns a live `ResponseBody` stream that leaks OkHttp connections and buffers if not closed.
- **Solution:** Defined `ImageApiService` with `@Streaming`, `@GET`, and `@Url` returning `ResponseBody`. Inside `ImageRepository.downloadImage()`, both `responseBody.use { ... }` and `byteStream().use { ... }` are used on `Dispatchers.IO`, guaranteeing the stream and underlying socket are closed immediately after `BitmapFactory.decodeStream` completes or if an exception/cancellation occurs.

## 3. Eliminating Memory Leaks from Custom `CoroutineScope`
- **Problem:** Using an unmanaged `CoroutineScope(Dispatchers.Main)` keeps references to the `Activity`, `ImageView`, and downloaded `Bitmap` alive until the network call or CPU filter finishes—even after the user presses Back on Screen 2 (`CatActivity`).
- **Solution:** Replaced the custom scope with `lifecycleScope` in both `MainActivity` and `CatActivity`. Furthermore, in `onDestroy()`, both activities explicitly cancel `activeJob`, clear `imageView.setImageDrawable(null)`, and set `currentBitmap = null` so `Activity`, `ResponseBody`, and `Bitmap` instances are immediately eligible for garbage collection.

## 4. `CancellationException` Swallowing in `try-catch` Blocks
- **Problem:** Wrapping coroutine calls in `try { ... } catch (e: Exception)` to display error `Toast` messages can accidentally catch `CancellationException` when the user navigates back mid-download or mid-filter. Swallowing `CancellationException` breaks structured concurrency and can trigger UI `Toast` calls on a destroyed `Activity`.
- **Solution:** Created `ErrorUtils.handleImageError(context, throwable)` which explicitly checks `if (throwable is CancellationException) throw throwable` before mapping `HttpException`, `IOException`, and decoding failures to user-friendly `Toast` messages.

## 5. Main-Thread Blocking & Redundant `async { ... }.await()`
- **Problem:** Performing `BitmapFactory.decodeStream` or pixel-by-pixel `Filter.apply(...)` on the main thread causes UI freezes/ANRs, while wrapping a single sequential call in `async { ... }.await()` adds unnecessary coroutine allocation overhead.
- **Solution:** Replaced `async { ... }.await()` with `withContext(Dispatchers.IO)` for network/stream decoding and `withContext(Dispatchers.Default)` for CPU-intensive sepia pixel manipulation in `Filter.apply(source)`, with `ensureActive()` checks to respect cancellation.

## 6. UI State Races During Download and Filtering
- **Problem:** Allowing the user to tap **Apply Filter** before the image finishes downloading or while a filter is already running can trigger null-bitmap errors or overlapping filter jobs.
- **Solution:** Added `setLoadingState(isLoading, hasBitmap)` in both activities to show the `ProgressBar` and keep the **Apply Filter** button disabled during downloads and active filtering, re-enabling it only when a valid `Bitmap` is ready.

## 7. Local Build Environment & AGP 9 / Hilt Compatibility
- **Problem:** `java` and `ANDROID_HOME` were not configured on the default system `PATH`, and only `android-37.0` / `android-37.1` SDK platforms and Gradle `9.4.1+` distributions were cached locally. Additionally, AGP `8.9.1` rejected the `android-37.0` SDK format, and older Hilt versions (`2.51.1` / `2.56.2`) failed under AGP `9.2.1` with `Android BaseExtension not found` and `org.jetbrains.kotlin.android` built-in Kotlin conflicts.
- **Solution:** Configured the build to use Android Studio's bundled JBR (`JAVA_HOME`), `$env:LOCALAPPDATA\Android\Sdk` (`ANDROID_HOME`), AGP `9.2.1` with `com.android.legacy-kapt`, `compileSdk = 37`, and Hilt `2.59.2` (which supports AGP 9). Verified full compilation via `:app:assembleDebug` (`BUILD SUCCESSFUL`).
