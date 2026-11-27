# Compose Shader Engine — Roadmap

### 🏁 Milestone 1: Core Engine Bootstrap (`1.0.0-alpha01`) — *Current*
- [x] Multiplatform project structure using modern AGP 9.0 and Kotlin 2.2+.
- [x] Modular `build-logic` convention plugins (`cse.kmp.library`, `cse.core`, `cse.cmp.application`).
- [x] Package contracts and directory structure under `pro.jayeshseth.shaderengine`.
- [x] Maven Local and Maven Central publishing pipelines configured via `com.vanniktech.maven.publish`.
- [x] Base multiplatform sample application shell (`:sample`).
- [x] Architecture handover documentation under `ai/HANDOVER.md`.

---

### 🚀 Milestone 2: Dual-Tier Core Implementation (`1.0.0-alpha02`)
- [ ] **Play Store & Release Hardening**:
  - Enable R8 shrinking/obfuscation (`isMinifyEnabled = true`, `isShrinkResources = true`) so `mapping.txt` deobfuscation symbols are bundled automatically in `.aab`.
  - Include native debug symbols (`ndk { debugSymbolLevel = "FULL" }`) in `:androidApp` release builds.
  - Configure Play Console internal/closed track testers and bump `version-code` in `gradle/libs.versions.toml` prior to the next tag release.
- [ ] Implement `ShaderController` with high-precision monotonic frame clock.
- [ ] Implement `UniformBuffer` with zero-allocation byte caching.
- [ ] Implement `PlatformRuntimeShader` Android delegate (`RuntimeShader` API 33+).
- [ ] Implement `PlatformRuntimeShader` Desktop delegate (`org.jetbrains.skia.RuntimeEffect`).
- [ ] Implement `ShaderPreprocessor` for AGSL/SkSL normalization.
- [ ] Implement `Modifier.generativeShaderCanvas` and `Modifier.shaderPointerInput`.

---

### 🌊 Milestone 3: Transition Layouts & Pure Canvas Engine (`1.0.0-beta01`)
- [ ] Implement `ShaderTransitionLayout` with hardware `GraphicsLayer.record` snapshotting.
- [ ] Implement interactive drag scrubbing with `Animatable` spring physics.
- [ ] Implement `CanvasTransitionLayout` for API 21+ fallback:
  - 2D Triangle mesh deformation (`drawVertices`).
  - Swirl vortex and fluid ripple wave equations.
  - 3-pass lateral RGB chromatic split using `ColorMatrix` and `BlendMode.Plus`.
  - 2.5D door swing with dynamic ambient occlusion shadows.
  - Parametric path clipping (Iris, Radar sweep, Nautilus spiral, Bayer dither).
- [ ] 30+ dual-input transition presets (Fluids, 3D/Origami, Warps, Retro Glitch, Light/Pyro).

---

### 🔮 Milestone 4: Optical Lenses & Sensory Extensions (`1.0.0-beta02`)
- [ ] Real-time optical lens modifiers (Magnifying dome, Frosted prism, Thermal infrared, CRT scanlines).
- [ ] `CameraStreamSampler` integration for real-time live camera feed distortion.
- [ ] Audio reactivity module (FFT frequency spectrum uniform injection).

---

### 🏆 Milestone 5: General Availability (`1.0.0`)
- [ ] Multiplatform sample playground gallery app with interactive preset switcher.
- [ ] 120 FPS performance benchmark suite.
- [ ] Dokka API documentation site.
- [ ] Official release on Maven Central.
