#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);

// Dark world with neon edges.
float grey(vec2 offset) {
    return dot(texture(InSampler, texCoord + offset / InSize).rgb, LUMA);
}

void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    float gx = grey(vec2(1.0, 0.0)) - grey(vec2(-1.0, 0.0));
    float gy = grey(vec2(0.0, 1.0)) - grey(vec2(0.0, -1.0));
    float edge = clamp(length(vec2(gx, gy)) * 4.0, 0.0, 1.0);
    vec3 neon = mix(vec3(0.1, 0.95, 1.0), vec3(1.0, 0.2, 0.9), texCoord.x);
    vec3 base = c * vec3(0.30, 0.30, 0.55);
    fragColor = vec4(base + neon * edge, 1.0);
}
