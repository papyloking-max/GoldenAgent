# Security Policy – GoldenAgent

## Supported Versions
| Version | Supported |
|----------|-----------|
| 1.0.x    | ✅ |

## Reporting a Vulnerability
Email security@goldenagent.app (placeholder) – please include reproduction steps, device / Android version, and impact.

We aim to triage within 72h.

## Security Model
- All elevated operations (shell, ADB, Shizuku, Termux, SSH, file write outside workspace, Git push, network plugin install) require explicit user consent via ConsentManager + BiometricPrompt.
- Secrets (API keys, GitHub PAT) stored in EncryptedSharedPreferences backed by Android Keystore (AES256_GCM).
- Network: cleartext disabled, networkSecurityConfig enforced, certificate pinning ready in OkHttp.
- Plugin sandbox: DexClassLoader isolated, permissions declared in PluginManifest, user-granted per-plugin.
- No CoT/reasoning traces are exposed in UI or logs.
- Local model inference (llama.cpp / GGUF) runs fully offline if configured.
- Biometric authentication gate available for privileged tools.
- FileProvider scoped to workspace only.

Do NOT bypass consent gates. PRs removing security checks will be rejected.
