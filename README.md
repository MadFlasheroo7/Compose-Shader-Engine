# Compose Shader Engine

[![Maven Central](https://img.shields.io/maven-central/v/pro.jayeshseth.shaderengine/compose-shader-engine)](https://central.sonatype.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2+-blue.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.7+-green.svg)](https://jetbrains.com/compose)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

A high-performance, real-time AGSL, SkSL, and Pure Canvas shader engine for **Jetpack Compose Multiplatform**. 

Empowers Compose developers to craft GPU-accelerated visual effects, dual-input screen transitions, procedural generative art, and optical lenses across **Android, Desktop (JVM), iOS, and Web (Wasm/JS)** with a unified, zero-recomposition declarative API.

---

## Features

- ⚡ **Dual-Tier Graphics Architecture**:
  - **Hardware Tier (Android 13+ / Desktop Skia)**: Direct GPU fragment shader execution using AGSL and SkSL (`RuntimeShader` / `RuntimeEffect`).
  - **Pure Canvas Tier (Android 5.0+ API 21, iOS, Web)**: 100% shader-free mathematical emulation using Compose `DrawScope`, 2D triangle mesh deformation (`drawVertices`), 2.5D perspective scaling, and channel-isolation `ColorMatrix` filters.
- 🎨 **Unified Declarative API**: Use `Modifier.generativeShaderCanvas(controller)` and `ShaderTransitionLayout` without managing low-level render passes or JNI bindings.
- 🚀 **Zero-Recomposition Snapshot Pipeline**: Captures live Composable hierarchies into hardware `GraphicsLayer` surfaces and pumps GPU uniforms every frame without triggering Compose recomposition passes.
- 🎛️ **Dual-Input Transition Layouts**: High-performance transitions with interactive horizontal drag scrubbing and spring snap physics.
- 📦 **Multiplatform Ready**: Supports Android (API 21+), Desktop JVM (macOS, Linux, Windows), iOS, and Web (Wasm/JS).

---

## Installation

Add the dependency to your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("pro.jayeshseth.shaderengine:compose-shader-engine:1.0.0-alpha01")
}
```

---

## Quick Start

```kotlin
// 1. Declare your AGSL / SkSL shader
val MyShader = """
    uniform float2 resolution;
    uniform float time;
    uniform float progress;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution;
        return half4(uv.x, uv.y, sin(time) * 0.5 + 0.5, 1.0);
    }
"""

// 2. Drive it with ShaderController in Compose
@Composable
fun ShaderDemoScreen() {
    val controller = rememberShaderController(MyShader)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .generativeShaderCanvas(controller) {
                float("progress", 0.5f)
            }
    )
}
```

---

## Screenshots

<p align="center">
  <img src="distribution/assets/feature-graphic.png" alt="Compose Shader Engine Feature Graphic" width="720" />
</p>

### Phone
| Home | Transitions (Water Droplets) | Canvas (Quantum Core 3D) | Content (Liquid Glass) | About |
| :---: | :---: | :---: | :---: | :---: |
| <img src="distribution/screenshots/phone/01_home.png" width="160" /> | <img src="distribution/screenshots/phone/02_transitions.png" width="160" /> | <img src="distribution/screenshots/phone/03_canvas.png" width="160" /> | <img src="distribution/screenshots/phone/04_content.png" width="160" /> | <img src="distribution/screenshots/phone/05_about.png" width="160" /> |

### Tablet
| Home | Transitions (Water Droplets) | Canvas (Quantum Core 3D) | Content (Liquid Glass) | About |
| :---: | :---: | :---: | :---: | :---: |
| <img src="distribution/screenshots/tablet/01_home.png" width="220" /> | <img src="distribution/screenshots/tablet/02_transitions.png" width="220" /> | <img src="distribution/screenshots/tablet/03_canvas.png" width="220" /> | <img src="distribution/screenshots/tablet/04_content.png" width="220" /> | <img src="distribution/screenshots/tablet/05_about.png" width="220" /> |

### Desktop
| Home | Transitions (Water Droplets) | Canvas (Quantum Core 3D) | Content (Liquid Glass) | About |
| :---: | :---: | :---: | :---: | :---: |
| <img src="distribution/screenshots/desktop/01_home.png" width="220" /> | <img src="distribution/screenshots/desktop/02_transitions.png" width="220" /> | <img src="distribution/screenshots/desktop/03_canvas.png" width="220" /> | <img src="distribution/screenshots/desktop/04_content.png" width="220" /> | <img src="distribution/screenshots/desktop/05_about.png" width="220" /> |

---

## Supported Platforms

| Platform | Graphics Engine | Tier Support |
| :--- | :--- | :--- |
| **Android (API 33+)** | Hardware AGSL (`RuntimeShader`) | Full Hardware Tier + Pure Canvas |
| **Android (API 21–32)** | Compose `DrawScope` & Skia Canvas | Pure Canvas Tier (`drawVertices`) |
| **Desktop (macOS/Win/Linux)** | Skiko / Skia `RuntimeEffect` | Full Hardware Tier + Pure Canvas |
| **iOS / Web (Wasm & JS)** | Skiko / Canvas Rendering | Pure Canvas Tier |

---

## Roadmap

See [ROADMAP.md](ROADMAP.md) for milestone goals and planned features.

## License

```
Copyright 2026 Jayesh Seth (MadFlasher)

Licensed under the Apache License, Version 2.0.
```
