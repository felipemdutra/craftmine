package com.dutra.world;

import com.dutra.client.gl.VertexBuffer;
import com.dutra.client.render.ChunkMeshBuilder;
import com.dutra.client.render.RenderSystem;
import com.dutra.client.render.VertexFormats;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3i;

import java.util.Arrays;

public class Chunk {
	public static final int SIDE_LENGTH = 16;

	private final Vector3i pos;
	private final VertexBuffer vertexBuffer;
	private final World world;
	private final Matrix4f modelMatrix;
	private final byte[][][] blocks = new byte[SIDE_LENGTH][SIDE_LENGTH][SIDE_LENGTH];

	private boolean dirty;

	public Chunk(World world, Vector3i pos) {
		this.pos = pos;
		this.world = world;
		modelMatrix = new Matrix4f();
		modelMatrix.translate(pos.x * SIDE_LENGTH, pos.y * SIDE_LENGTH, pos.z * SIDE_LENGTH);
		vertexBuffer = new VertexBuffer(VertexFormats.POSITION_TEXTURE, VertexBuffer.Usage.DYNAMIC);

		initBlocks();
	}

	public void markDirty() {
		dirty = true;
	}

	public boolean isDirty() {
		return dirty;
	}

	public World getWorld() {
		return world;
	}

	public void unmarkDirty() {
		dirty = false;
	}

	public boolean placeBlock(byte blockId, int x, int y, int z) {
		if (isPosInChunk(x, y, z)) {
			blocks[x][y][z] = blockId;
			markDirty();
			return true;
		}

		return false;
	}

	public boolean removeBlock(int x, int y, int z) {
		if (isPosInChunk(x, y, z)) {
			blocks[x][y][z] = Blocks.AIR.getId();
			markDirty();
			return true;
		}

		return false;
	}

	private void initBlocks() {
		if (pos.y >= 0) {
			for (int x = 0; x < SIDE_LENGTH; ++x) {
				for (int y = 0; y < SIDE_LENGTH; ++y) {
					Arrays.fill(blocks[x][y], Blocks.AIR.getId());
				}
			}

			return;
		}

		for (int x = 0; x < SIDE_LENGTH; ++x) {
			for (int y = 0; y < SIDE_LENGTH; ++y) {
				for (int z = 0; z < SIDE_LENGTH; ++z) {
					blocks[x][y][z] = y == SIDE_LENGTH-1 ? Blocks.GRASS.getId() : Blocks.STONE.getId();
				}
			}
		}
	}

	public void buildChunkMesh(ChunkMeshBuilder builder) {
		builder.build(this, vertexBuffer);
		dirty = false;
	}

	public boolean isPosInChunk(Vector3i blockPos) {
		return isPosInChunk(blockPos.x, blockPos.y, blockPos.z);
	}

	public boolean isPosInChunk(int x, int y, int z) {
		return x >= 0 && x < SIDE_LENGTH &&
				y >= 0 && y < SIDE_LENGTH &&
				z >= 0 && z < SIDE_LENGTH;
	}

	public boolean isFaceVisible(Block.Face face, int x, int y, int z) {
		if (!isPosInChunk(x, y, z)) {
			return true;
		}

		Vector3i neighborBlockPos = new Vector3i(x + face.normal.x, y + face.normal.y, z + face.normal.z);

		if (!isPosInChunk(neighborBlockPos)) {
			Vector3i neighborChunkPos = this.pos.add(face.normal, new Vector3i());
			Chunk neighborChunk = world.getChunk(neighborChunkPos);

			if (neighborChunk != null) {
				Block neighborChunkBlock = neighborChunk.getBlockAt(
						Math.floorMod(neighborBlockPos.x, SIDE_LENGTH),
						Math.floorMod(neighborBlockPos.y, SIDE_LENGTH),
						Math.floorMod(neighborBlockPos.z, SIDE_LENGTH)
				);

				return !(neighborChunkBlock == null) && neighborChunkBlock.isAir();
			}

			return true;
		}

		Block neighborBlock = getBlockAt(neighborBlockPos);
		if (neighborBlock != null) {
			return neighborBlock.isAir();
		}

		return true;
	}

	public @Nullable Block getBlockAt(Vector3i blockPos) {
		return getBlockAt(blockPos.x, blockPos.y, blockPos.z);
	}

	public void draw() {
		RenderSystem.uploadModelMatrix(modelMatrix);
		vertexBuffer.draw();
	}

	public @Nullable Block getBlockAt(int x, int y, int z) {
		return Blocks.getBlock(blocks[x][y][z]);
	}

	public byte[][][] getBlocks() {
		return blocks;
	}

	public Vector3i getPos() {
		return pos;
	}
}
