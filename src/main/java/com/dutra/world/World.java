package com.dutra.world;

import com.dutra.client.CraftmineClient;
import com.dutra.entity.PlayerEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3i;

import java.util.HashMap;
import java.util.Map;

public class World {
	public static final int WORLD_HEIGHT = 1;			// 1 chunk for now
	private final Map<Vector3i, Chunk> loadedChunks;
	private final CraftmineClient client;
	private @Nullable Chunk lastChunk;

	public World(CraftmineClient client) {
		this.client = client;
		loadedChunks = new HashMap<>();
	}

	public @Nullable Block getBlockAt(int worldX, int worldY, int worldZ) {
		Chunk chunk = getChunkFromWorldCoordinates(worldX, worldY, worldZ);
		if (chunk != null) {
			return chunk.getBlockAt(getBlockPosInChunk(worldX, worldY, worldZ));
		}

		return null;
	}

	public Vector3i getBlockPosInChunk(int worldX, int worldY, int worldZ) {
		int x = Math.floorMod(worldX, Chunk.SIDE_LENGTH);
		int y = Math.floorMod(worldY, Chunk.SIDE_LENGTH);
		int z = Math.floorMod(worldZ, Chunk.SIDE_LENGTH);
		return new Vector3i(x, y, z);
	}

	public @Nullable Chunk getChunkFromWorldCoordinates(int x, int y, int z) {
		int cx = Math.floorDiv(x, Chunk.SIDE_LENGTH);
		int cy = Math.floorDiv(y, Chunk.SIDE_LENGTH);
		int cz = Math.floorDiv(z, Chunk.SIDE_LENGTH);
		return this.getChunk(cx, cy, cz);
	}

	public void initWorld() {
		generateInitialChunks();
	}

	public boolean tryPlaceBlock(byte blockId, int x, int y, int z) {
		Chunk chunk = getChunkFromWorldCoordinates(x, y, z);
		if (chunk != null) {
			Vector3i blockPos = getBlockPosInChunk(x, y, z);
			return tryPlaceBlock(blockId, chunk, blockPos.x, blockPos.y, blockPos.z);
		}

		return false;
	}

	public boolean tryPlaceBlock(byte blockId, Chunk chunk, int cx, int cy, int cz) {
		Block existingBlock = chunk.getBlockAt(cx, cy, cz);
		if (existingBlock == null || !existingBlock.isAir()) {
			return false;
		}

		if (chunk.placeBlock(blockId, cx, cy, cz)) {
			chunk.markDirty();
			markNeighborsDirty(chunk);
			return true;
		}

		return false;
	}

	public boolean tryBreakBlock(int x, int y, int z) {
		Chunk chunk = getChunkFromWorldCoordinates(x, y, z);
		if (chunk != null) {
			Vector3i blockPos = getBlockPosInChunk(x, y, z);
			return tryBreakBlock(chunk, blockPos.x, blockPos.y, blockPos.z);
		}

		return false;
	}

	private void markNeighborsDirty(Chunk chunk) {
		for (Block.Face dir : Block.Face.values()) {
			Chunk neighbor = getChunk(chunk.getPos().x + dir.normal.x, chunk.getPos().y + dir.normal.y, chunk.getPos().z + dir.normal.z);
			if (neighbor != null) {
				neighbor.markDirty();
			}
		}
	}

	public boolean tryBreakBlock(Chunk chunk, int cx, int cy, int cz) {
		if (chunk.removeBlock(cx, cy, cz)) {
			chunk.markDirty();
			markNeighborsDirty(chunk);
			return true;
		}

		return false;
	}

	public Vector3i getPlayerChunkPos(PlayerEntity player) {
		int x = (int) Math.floor(player.getPos().x / Chunk.SIDE_LENGTH);
		int y = (int) Math.floor(player.getPos().y / Chunk.SIDE_LENGTH);
		int z = (int) Math.floor(player.getPos().z / Chunk.SIDE_LENGTH);
		return new Vector3i(x, y, z);
	}

	private void generateInitialChunks() {
		Vector3i playerChunkPos = getPlayerChunkPos(client.player);
		for (int x = -client.getRenderDistance(); x <= client.getRenderDistance(); ++x) {
			for (int y = -WORLD_HEIGHT; y < 1; ++y) {
				for (int z = -client.getRenderDistance(); z <= client.getRenderDistance(); ++z) {
					Vector3i chunkWorldPos = new Vector3i(x + playerChunkPos.x, y, z + playerChunkPos.z);
					loadedChunks.put(chunkWorldPos, new Chunk(this, chunkWorldPos));
				}
			}
		}

		loadedChunks.forEach((chunkPos, chunk) -> chunk.buildChunkMesh(client.gameRenderer.getChunkMeshBuilder()));
	}

	public @Nullable Chunk getChunk(Vector3i chunkPos) {
		return loadedChunks.get(chunkPos);
	}

	public @Nullable Chunk getChunk(int x, int y, int z) {
		return getChunk(new Vector3i(x, y, z));
	}

	public void tick() {
		// TODO: add infinite chunk loading/unloading

		loadedChunks.forEach((chunkPos, chunk) -> {
			if (chunk.isDirty()) {
				chunk.buildChunkMesh(client.gameRenderer.getChunkMeshBuilder());
			}
		});
	}

	public void draw() {
		loadedChunks.forEach((chunkPos, chunk) -> chunk.draw());
	}
}
