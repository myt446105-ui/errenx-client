#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);

// Warm pastel colours with a gentle glow.
void main() {
    vec2 px = 1.0 / InSize;
    vec3 c = texture(InSampler, texCoord).rgb;
    vec3 glow = vec3(0.0);
    for (int i = 0; i < 16; i++) {
        float a = float(i) * 2.39996;
        float r = 3.0 + float(i);
        glow += max(texture(InSampler, texCoord + vec2(cos(a), sin(a)) * r * px).rgb - 0.55, 0.0);
    }
    c += glow / 16.0 * 1.2;
    c = mix(vec3(dot(c, LUMA)), c, 1.35);
    c *= mix(vec3(1.10, 0.98, 1.08), vec3(0.95, 1.02, 1.15), texCoord.y);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
