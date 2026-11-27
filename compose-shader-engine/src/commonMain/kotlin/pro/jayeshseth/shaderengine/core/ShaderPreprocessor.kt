package pro.jayeshseth.shaderengine.core

/**
 * Normalizes input shader sources for cross-platform SkSL and AGSL execution,
 * injecting standard library headers and math constants.
 *
 * ### Translation Example: Input -> AGSL & Skia (SkSL)
 *
 * #### 1. Input Shader (Universal Authoring Format):
 * ```glsl
 * layout(color) uniform vec4 tintColor;
 * uniform shader content;
 * uniform float2 resolution;
 * uniform float progress;
 *
 * vec4 main(vec2 fragCoord) {
 *     vec2 uv = fragCoord / resolution;
 *     float angle = progress * PI * 2.0;
 *     return content.eval(fragCoord) * tintColor;
 * }
 * ```
 *
 * #### 2. Translated for Android (AGSL - API 33+):
 * - Preserves `layout(color)` for wide-gamut / sRGB color space conversion.
 * - Injects missing `PI` constant if referenced.
 * ```glsl
 * const float PI = 3.14159265359;
 * layout(color) uniform vec4 tintColor;
 * uniform shader content;
 * uniform float2 resolution;
 * uniform float progress;
 *
 * vec4 main(vec2 fragCoord) {
 *     vec2 uv = fragCoord / resolution;
 *     float angle = progress * PI * 2.0;
 *     return content.eval(fragCoord) * tintColor;
 * }
 * ```
 *
 * #### 3. Translated for Skia (SkSL - Desktop JVM, iOS, Web):
 * - Strips `layout(color)` (SkSL runtime effects reject layout qualifiers).
 * - Injects missing `PI` constant if referenced.
 * ```glsl
 * const float PI = 3.14159265359;
 * uniform vec4 tintColor;
 * uniform shader content;
 * uniform float2 resolution;
 * uniform float progress;
 *
 * vec4 main(vec2 fragCoord) {
 *     vec2 uv = fragCoord / resolution;
 *     float angle = progress * PI * 2.0;
 *     return content.eval(fragCoord) * tintColor;
 * }
 * ```
 */
object ShaderPreprocessor {
    private val LAYOUT_COLOR_REGEX = Regex("""layout\s*\(\s*color\s*\)\s*""")
    private val PI_DECLARATION_REGEX = Regex("""\b(const\s+float\s+PI|float\s+PI|#define\s+PI)\b""")
    private val PI_USAGE_REGEX = Regex("""\bPI\b""")

    /**
     * Preprocesses an input shader string for Android targets (API 33+).
     *
     * Ensures math constants like `PI` are declared while preserving AGSL-specific
     * attributes like `layout(color)`.
     */
    fun preprocessForAndroid(source: String): String {
        var processed = source
        if (PI_USAGE_REGEX.containsMatchIn(processed) && !PI_DECLARATION_REGEX.containsMatchIn(processed)) {
            processed = "const float PI = 3.14159265359;\n$processed"
        }
        return processed
    }

    /**
     * Preprocesses an input shader string to run cleanly across Skiko / Skia targets.
     *
     * Strips `layout(color)` tags (unsupported in SkSL) and injects missing `PI` declarations.
     */
    fun preprocessForSkia(source: String): String {
        var processed = source.replace(LAYOUT_COLOR_REGEX, "")
        if (PI_USAGE_REGEX.containsMatchIn(processed) && !PI_DECLARATION_REGEX.containsMatchIn(processed)) {
            processed = "const float PI = 3.14159265359;\n$processed"
        }
        return processed
    }
}
