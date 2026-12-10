#version 330

#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in vec3 Position;

out vec4 projection;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    projection = projection_from_position(gl_Position);
}
