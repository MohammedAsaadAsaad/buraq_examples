# ⚡ Buraq Examples (`buraq_examples`)

Complete, real-world cross-platform applications built with the **[Buraq UI Framework](https://github.com/MohammedAsaadAsaad/buraq)** (100% Pure Quds).

---

## Applications

### 1. Buraq Pulse — براق نبض (`apps/buraq_pulse`)
A full multi-screen, multi-Activity productivity & focus application featuring:
- **Authentic Tajawal Typography** (`Tajawal-Medium`) baked into Buraq's multi-script GPU Glyph Atlas.
- **Smooth Spring-Animated Dark ⇄ Light Theme Morphing** across all surfaces, shadows, borders, and text.
- **Instant Arabic RTL ⇄ English LTR Switching** with automatic layout mirroring.
- **Separate Transparent Android Activity (`OverlayActivity`)**:
  - Declared as a distinct translucent `<activity>` (`Theme.Translucent.NoTitleBar` + `PixelFormat.TRANSLUCENT` + `EGL_ALPHA_SIZE = 8`).
  - Launched directly from `MainActivity` via pure-Quds JNI (`buraq_platform_android`), sharing the exact same native process and `buraq_core` Reactive Store for **zero-latency live data sync** (Focus Timer, Task Checkboxes, Theme Morph, Language Toggle).
- **Continuous Background Focus Timer Service** ticking across tabs and activities.

#### Verified Release Builds (`apps/buraq_pulse/build_all.sh`)
| Platform | Target | Artifact Size |
|---|---|---|
| **Web (Wasm32)** | WebAssembly + WebGL 2.0 | **244 KB** (**66.2 KB** gzipped, `896 KB` heap) |
| **Linux x86_64** | X11 + OpenGL 3.3 Core | **274 KB** |
| **Android APK** | Dual-ABI (`arm64-v8a` + `x86_64`), 16 KB aligned, v2+v3 signed | **597 KB** ([`releases/buraq_pulse.apk`](releases/buraq_pulse.apk)) |
| **Windows x86_64** | Win32 + OpenGL 3.3 Core | **1001 KB** |
