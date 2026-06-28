# Contributing to GoldenAgent

Thanks for helping build a production AI agent for Android.

## Development Setup
- Android Studio Koala+
- JDK 17
- Android SDK 35

```
git clone <repo>
cd GoldenAgent
./gradlew assembleDebug
```

## Architecture
- Clean Architecture + MVVM
- Kotlin, Coroutines, Flow
- Hilt DI
- Compose Material 3
- Room / DataStore
- Retrofit / OkHttp

Do not introduce TODOs in production code. Implement fully or leave out.

## PR Checklist
- [ ] `./gradlew testDebugUnitTest` passes
- [ ] `./gradlew lintDebug` clean
- [ ] No hard-coded secrets
- [ ] All elevated operations gated by ConsentManager / BiometricPrompt
- [ ] License headers preserved
- [ ] Update docs/ if API changes

## Code Style
Kotlin official. ktlint enforced in CI.

## Security
Report vulnerabilities privately. All shell/ADB/Shizuku/SSH actions require explicit user consent.

## License
By contributing you agree your contributions are licensed under Apache-2.0.
