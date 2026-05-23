package com.dutra.client.render;

import com.dutra.client.gl.VertexBuffer;
import com.dutra.world.Blocks;
import com.dutra.world.Chunk;
import com.dutra.world.Block;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ChunkMeshBuilder {
	public static final int[] FACE_INDICES = {
		0, 1, 2,
		2, 3, 0
	};

	public static final int NUM_VERTICES_IN_FACE = 4;
	public static final int NUM_INDICES_IN_FACE = 6;

	public ChunkMeshBuilder() {
	}

	public void build(Chunk chunk, VertexBuffer buffer) {
		int vertexCount = 0, indexCount = 0;

		for (byte x = 0; x < Chunk.SIDE_LENGTH; ++x) {
			for (byte y = 0; y < Chunk.SIDE_LENGTH; ++y) {
				for (byte z = 0; z < Chunk.SIDE_LENGTH; ++z) {
					Block block = chunk.getBlockAt(x, y, z);
					assert block != null;
					if (block.isAir()) {
						continue;
					}

					for (Block.Face face : Block.Face.values()) {
						if (chunk.isFaceVisible(face, x, y, z)) {
							vertexCount += NUM_VERTICES_IN_FACE;
							indexCount += NUM_INDICES_IN_FACE;
						}
					}
				}
			}
		}

		if (vertexCount == 0) {
			return;
		}

		ByteBuffer verticesData = ByteBuffer.allocateDirect(buffer.getFormat().getVertexSizeBytes() * vertexCount).order(ByteOrder.nativeOrder());
		int[] indicesData = new int[indexCount];

		int vertexOffset = 0;
		int currIndexCount = 0;

		for (byte x = 0; x < Chunk.SIDE_LENGTH; ++x) {
			for (byte y = 0; y < Chunk.SIDE_LENGTH; ++y) {
				for (byte z = 0; z < Chunk.SIDE_LENGTH; ++z) {
					Block block = chunk.getBlockAt(x, y, z);
					assert block != null;

					if (block.isAir()) {
						continue;
					}

					for (Block.Face face : Block.Face.values()) {
						if (chunk.isFaceVisible(face, x, y, z)) {
							addVertexDataForFace(block.getId(), face, x, y, z, verticesData);
							addIndexDataForFace(vertexOffset, currIndexCount, indicesData);
							vertexOffset += NUM_VERTICES_IN_FACE;
							currIndexCount += NUM_INDICES_IN_FACE;
						}
					}
				}
			}
		}

		chunk.unmarkDirty();

		verticesData.flip();
		buffer.upload(verticesData, indicesData);
	}

	private void putVertex(float x, float y, float z, float u, float v, int texture, ByteBuffer verticesOut) {
		verticesOut.putFloat(x).putFloat(y).putFloat(z).putFloat(u).putFloat(v).putInt(texture);
	}

	private void addVertexDataForFace(int blockId, Block.Face face, int x, int y, int z, ByteBuffer verticesOut) {
		int texture = 2; // default to stone texture

		if (blockId == Blocks.GRASS.getId()) {
			switch (face) {
				case TOP, BOTTOM -> texture = 0;
				case RIGHT, LEFT, FRONT, BACK -> texture = 1;
			}
		} else if (blockId == Blocks.WOODEN_PLANKS.getId()) {
			texture = 3;
		}

		switch (face) {
			case RIGHT -> {
				putVertex(0.5f + x, -0.5f + y, 0.5f + z, 0.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x, -0.5f + y, -0.5f + z,  1.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x,  0.5f + y, -0.5f + z,  1.0f, 1.0f, texture, verticesOut);
				putVertex(0.5f + x,  0.5f + y,  0.5f + z,  0.0f, 1.0f, texture, verticesOut);
			}

			case LEFT -> {
				putVertex(-0.5f + x, -0.5f + y, -0.5f + z,  0.0f, 0.0f, texture, verticesOut);
				putVertex(-0.5f + x, -0.5f + y,  0.5f + z,  1.0f, 0.0f, texture, verticesOut);
				putVertex(-0.5f + x,  0.5f + y,  0.5f + z,  1.0f, 1.0f, texture, verticesOut);
				putVertex(-0.5f + x,  0.5f + y, -0.5f + z,  0.0f, 1.0f, texture, verticesOut);
			}

			case FRONT -> {
				putVertex(-0.5f + x, -0.5f + y,  0.5f + z,  0.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x, -0.5f + y,  0.5f + z,  1.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x,  0.5f + y,  0.5f + z,  1.0f, 1.0f, texture, verticesOut);
				putVertex(-0.5f + x,  0.5f + y,  0.5f + z,  0.0f, 1.0f, texture, verticesOut);
			}

			case BACK -> {
				putVertex(0.5f + x, -0.5f + y, -0.5f + z,  0.0f, 0.0f, texture, verticesOut);
				putVertex(-0.5f + x, -0.5f + y, -0.5f + z,  1.0f, 0.0f, texture, verticesOut);
				putVertex(-0.5f + x,  0.5f + y, -0.5f + z,  1.0f, 1.0f, texture, verticesOut);
				putVertex(0.5f + x,  0.5f + y, -0.5f + z,  0.0f, 1.0f, texture, verticesOut);
			}

			case TOP -> {
				putVertex(-0.5f + x,  0.5f + y,  0.5f + z,  0.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x,  0.5f + y,  0.5f + z,  1.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x,  0.5f + y, -0.5f + z,  1.0f, 1.0f, texture, verticesOut);
				putVertex(-0.5f + x,  0.5f + y, -0.5f + z,  0.0f, 1.0f, texture, verticesOut);
			}

			case BOTTOM -> {
				putVertex(-0.5f + x, -0.5f + y, -0.5f + z,  0.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x, -0.5f + y, -0.5f + z,  1.0f, 0.0f, texture, verticesOut);
				putVertex(0.5f + x, -0.5f + y,  0.5f + z,  1.0f, 1.0f, texture, verticesOut);
				putVertex(-0.5f + x, -0.5f + y,  0.5f + z,  0.0f, 1.0f, texture, verticesOut);
			}

			default -> throw new RuntimeException("How?!");
		}
	}

	private void addIndexDataForFace(int vertexOffset, int currIndexCount, int[] indicesOut) {
		for (int i = 0; i < NUM_INDICES_IN_FACE; ++i) {
			indicesOut[i + currIndexCount] = FACE_INDICES[i] + vertexOffset;
		}
	}
}
