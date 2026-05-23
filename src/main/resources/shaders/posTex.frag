#version 330 core

flat in int textureIndex;
in vec2 localUv;

out vec4 FragColor;

uniform sampler2D atlas;

const int tilesPerRow = 16;
const int rowCount = 16;

void main() {
    int col = textureIndex % tilesPerRow;
    int row = textureIndex / tilesPerRow;

    row = rowCount - 1 - row;

    float uSize = 1.0 / tilesPerRow;
    float vSize = 1.0 / rowCount;
    float uStart = col * uSize;
    float vStart = row * vSize;

    vec2 uv = vec2(uStart + localUv.x * uSize, vStart + localUv.y * vSize);
    FragColor = texture(atlas, uv);
}
