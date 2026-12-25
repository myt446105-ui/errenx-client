#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);

// The world turns grey; only vivid colours stay.
void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    float hi = max(c.r, max(c.g, c.b));
    float lo = min(c.r, min(c.g, c.b));
    float keep = smoothstep(0.35, 0.65, (hi - lo) / max(hi, 0.001));
    fragColor = vec4(mix(vec3(dot(c, LUMA)), c, keep), 1.0);
}
