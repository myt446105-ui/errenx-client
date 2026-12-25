#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);

// Sharp in the middle, soft towards the edges.
void main() {
    vec2 px = 1.0 / InSize;
    float radius = smoothstep(0.18, 0.62, distance(texCoord, vec2(0.5))) * 9.0;
    vec3 sum = texture(InSampler, texCoord).rgb;
    float total = 1.0;
    for (int i = 1; i < 32; i++) {
        float a = float(i) * 2.39996;
        float r = sqrt(float(i) / 32.0) * radius;
        vec3 s = texture(InSampler, texCoord + vec2(cos(a), sin(a)) * r * px).rgb;
        float w = 1.0 + dot(s, LUMA) * dot(s, LUMA) * 3.0;
        sum += s * w;
        total += w;
    }
    fragColor = vec4(sum / total, 1.0);
}
