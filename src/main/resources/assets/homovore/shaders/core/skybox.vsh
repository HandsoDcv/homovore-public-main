#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;

layout(location = 0) out vec2 ndc;
layout(location = 1) out vec4 vColor;

void main() {
    ndc = Position.xy;
    vColor = Color;
    gl_Position = vec4(Position.xy, 1.0, 1.0);
}
