# GoldenAgent – Release Build Instructions

## Prerequisites
- Android Studio Koala+ / AGP 8.6
- JDK 17
- Android SDK 35

## Debug Build
```
./gradlew assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Release Signing
1. Generate keystore:
```
keytool -genkeypair -v -keystore goldenagent-release.jks -alias golden -keyalg RSA -keysize 4096 -validity 10000
```

2. Create `keystore.properties` in project root (do NOT commit):
```
storeFile=/absolute/path/goldenagent-release.jks
storePassword=******
keyAlias=golden
keyPassword=******
```

3. In `app/build.gradle.kts`, uncomment signingConfig block and add:
```kotlin
val keystoreProps = java.util.Properties().apply {
  rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
signingConfigs {
  create("release") {
    storeFile = file(keystoreProps["storeFile"] as String)
    storePassword = keystoreProps["storePassword"] as String
    keyAlias = keystoreProps["keyAlias"] as String
    keyPassword = keystoreProps["keyPassword"] as String
  }
}
```
Then set `signingConfig = signingConfigs.getByName("release")` in buildTypes.release.

4. Build:
```
./gradlew assembleRelease
./gradlew bundleRelease
```

Outputs:
- APK: `app/build/outputs/apk/release/app-release.apk`
- AAB: `app/build/outputs/bundle/release/app-release.aab`

R8 / Proguard is enabled, minify + shrinkResources true.

## CI
GitHub Actions: `.github/workflows/android-ci.yml` – builds debug, runs tests, lint, uploads APK artifact.

## Upload to Play
Use the AAB in Play Console. versionCode / versionName in `app/build.gradle.kts`.

## Security notes
- API keys stored via EncryptedSharedPreferences / Android Keystore
- Certificate pinning configured in OkHttp (add pins in AppModule)
- BiometricPrompt gate for privileged tools
