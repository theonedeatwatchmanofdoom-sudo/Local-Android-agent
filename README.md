# LocalMaxxer Android

An Android companion project inspired by [LocalMaxxer](https://github.com/LocalMaxxer/LocalMaxxer).

## Current prototype

- Android chat UI connected to an Ollama-compatible `/api/chat` endpoint.
- Voice input through Android speech recognition.
- Optional Android text-to-speech foundation.
- Saved routine notes ("training" prompts).
- Explicit opt-in Accessibility settings entry point.
- GitHub Actions APK build; pushing a tag such as `v0.1.0` publishes the APK to GitHub Releases.

## Model server

This APK does not bundle the desktop Rust/Vulkan inference engine or multi-gigabyte model weights. The upstream desktop project is an Electron application with a native Rust engine and platform-specific GPU backends; that engine is not a drop-in Android library. For now, run an Ollama-compatible server on a computer on the same Wi-Fi, then use **Server** in the app to enter its LAN address and model name. Do not expose the server to the public internet.

## Phone control and training

The prototype only declares an opt-in Accessibility Service foundation and saves user-written routine notes. It does not yet execute routines or control games. A future implementation must add explicit user-approved actions, visible run/stop controls, per-app limits and confirmation for sensitive actions. Android and individual games may restrict automation. Minecraft support is not guaranteed.

## Build

Requires JDK 17 and Gradle 8.9:

```sh
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Or push a version tag:

```sh
git tag v0.1.0
git push origin v0.1.0
```

The workflow attaches the debug APK to a GitHub Release. It is a test build, not a Play Store-signed production release.

## Upstream license

The original LocalMaxxer repository is MIT-licensed. This companion keeps attribution in the upstream link; see [LICENSE](LICENSE).
