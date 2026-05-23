package com.dutra.entity;

import com.dutra.entity.util.BoundingBox;
import com.dutra.world.Block;
import com.dutra.world.Blocks;
import com.dutra.world.World;
import com.dutra.world.util.BlockHitResult;
import org.joml.Vector3f;
import org.joml.Vector3i;

public class PlayerEntity extends Entity {
	private static final BoundingBox boundingBox = new BoundingBox(0.0f, 0.0f, 0.0f, 0.6f, 1.8f, 0.6f);
	private static final int MAX_REACH = 7;             // 7 blocks
	private boolean noClip;
	private byte heldBlockId = Blocks.WOODEN_PLANKS.getId();

	public PlayerEntity(World world) {
		super(world);
		setPos(0, 0, 0);
		noClip = true;
	}

	public void setNoClip(boolean noClip) {
		this.noClip = noClip;
	}

	public boolean isNoClipping() {
		return noClip;
	}

	public Vector3f getFrontVector() {
		Vector3f front = new Vector3f();
		front.x = (float) (Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)));
		front.y = (float) Math.sin(Math.toRadians(pitch));
		front.z = (float) (Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)));
		front.normalize();

		return front;
	}

	public BlockHitResult getTargetBlock() {
		Vector3f rayDirection = getFrontVector();

		Vector3f rayPos = new Vector3f(
				getPos().x + boundingBox.halfWidth(),
				getPos().y + eyeLevel + 0.4f,
				getPos().z + boundingBox.halfLength()
		);

		Vector3i rayGridPos = new Vector3i(
				(int)Math.floor(rayPos.x),
				(int)Math.floor(rayPos.y),
				(int)Math.floor(rayPos.z)
		);

		int stepX = rayDirection.x > 0 ? 1 : -1;
		int stepY = rayDirection.y > 0 ? 1 : -1;
		int stepZ = rayDirection.z > 0 ? 1 : -1;

		float tDeltaX = 1 / Math.abs(rayDirection.x);
		float tDeltaY = 1 / Math.abs(rayDirection.y);
		float tDeltaZ = 1 / Math.abs(rayDirection.z);

		float tMaxX, tMaxY, tMaxZ;
		if (Math.abs(rayDirection.x) < 0.0001f) {
			tMaxX = Float.POSITIVE_INFINITY;
		} else {
			tMaxX = ((stepX > 0 ? rayGridPos.x + 1 : rayGridPos.x) - rayPos.x) / rayDirection.x;
		}

		if (Math.abs(rayDirection.y) < 0.0001f) {
			tMaxY = Float.POSITIVE_INFINITY;
		} else {
			tMaxY = ((stepY > 0 ? rayGridPos.y + 1 : rayGridPos.y) - rayPos.y) / rayDirection.y;
		}

		if (Math.abs(rayDirection.z) < 0.0001f) {
			tMaxZ = Float.POSITIVE_INFINITY;
		} else {
			tMaxZ = ((stepZ > 0 ? rayGridPos.z + 1 : rayGridPos.z) - rayPos.z) / rayDirection.z;
		}

		Block.Face lastFace = null;

		for (int i = 0; i < MAX_REACH; ++i) {
			Block block = world.getBlockAt(rayGridPos.x, rayGridPos.y, rayGridPos.z);
			if (block != null && !block.isAir()) {
				if (lastFace == null) {
					continue;
				}

				return new BlockHitResult(true, block, rayGridPos, lastFace);
			}

			if (tMaxX < tMaxY && tMaxX < tMaxZ) {
				rayGridPos.x += stepX;
				tMaxX += tDeltaX;
				lastFace = stepX > 0 ? Block.Face.LEFT : Block.Face.RIGHT;
			} else if (tMaxY < tMaxX && tMaxY < tMaxZ) {
				rayGridPos.y += stepY;
				tMaxY += tDeltaY;
				lastFace = stepY > 0 ? Block.Face.BOTTOM : Block.Face.TOP;
			} else if (tMaxZ < tMaxX && tMaxZ < tMaxY){
				rayGridPos.z += stepZ;
				tMaxZ += tDeltaZ;
				lastFace = stepZ > 0 ? Block.Face.BACK : Block.Face.FRONT;
			}
		}

		return new BlockHitResult(false, null, null, null);
	}

	public boolean placeBlock() {
		BlockHitResult result = getTargetBlock();
		if (result.hit()) {
			int x = result.faceHit().normal.x + result.blockPos().x;
			int y = result.faceHit().normal.y + result.blockPos().y;
			int z = result.faceHit().normal.z + result.blockPos().z;
			System.out.println("Face hit=" + result.faceHit().name());
			return world.tryPlaceBlock(heldBlockId, x, y, z);
		}

		return false;
	}

	public boolean breakBlock() {
		BlockHitResult result = getTargetBlock();
		if (result.hit()) {
			world.tryBreakBlock(result.blockPos().x, result.blockPos().y, result.blockPos().z);
			return true;
		}

		return false;
	}

	@Override
	public void tick() {
		if (pos.y < -100) {
			pos.x = 0.0f;
			pos.y = 30.0f;
			pos.z = 0.0f;
		}

		lastX = pos.x;
		lastY = pos.y;
		lastZ = pos.z;

		if (noClip) {
			pos.x += velocity.x;
			pos.y += velocity.y;
			pos.z += velocity.z;

			velocity.x *= 0.8f;
			velocity.y *= 0.8f;
			velocity.z *= 0.8f;
			return;
		}

		applyGravity();

		if (velocity.y > 0) {
			setOnGround(false);
		}

		moveY(velocity.y);
		moveX(velocity.x);
		moveZ(velocity.z);

		float damping = isOnGround() ? GROUND_FRICTION : AIR_RESISTANCE;
		velocity.x *= damping;
		velocity.z *= damping;

		if (Math.abs(velocity.x) < 0.003f) {
			velocity.x = 0;
		}

		if (Math.abs(velocity.z) < 0.003f) {
			velocity.z = 0;
		}
	}

	private void moveY(float velY) {
		pos.y += velY;

		float worldMinX = pos.x + boundingBox.minX();
		float worldMaxX = pos.x + boundingBox.maxX();
		float worldMinY = pos.y + boundingBox.minY();
		float worldMaxY = pos.y + boundingBox.maxY();
		float worldMinZ = pos.z + boundingBox.minZ();
		float worldMaxZ = pos.z + boundingBox.maxZ();

		int minBlockX = (int) Math.floor(worldMinX);
		int maxBlockX = (int) Math.floor(worldMaxX);
		int minBlockY = (int) Math.floor(worldMinY);
		int maxBlockY = (int) Math.floor(worldMaxY);
		int minBlockZ = (int) Math.floor(worldMinZ);
		int maxBlockZ = (int) Math.floor(worldMaxZ);

		for (int x = minBlockX; x <= maxBlockX; ++x) {
			for (int y = minBlockY; y <= maxBlockY; ++y) {
				for (int z = minBlockZ; z <= maxBlockZ; ++z) {
					Block block = world.getBlockAt(x, y, z);
					if (block != null && !block.isAir()) {
						if (worldMinX < x + 1 && worldMaxX > x &&
							worldMinY < y + 1 && worldMaxY > y &&
							worldMinZ < z + 1 && worldMaxZ > z) {
							if (velY < 0) {
								pos.y = (y + 1) - boundingBox.minY();
								velocity.y = 0;
								setOnGround(true);
							} else {
								pos.y = y - boundingBox.maxY();
								velocity.y = 0;
							}

							return;
						}
					}
				}
			}
		}
	}

	private void moveX(float velX) {
		pos.x += velX;

		float worldMinX = pos.x + boundingBox.minX();
		float worldMaxX = pos.x + boundingBox.maxX();
		float worldMinY = pos.y + boundingBox.minY();
		float worldMaxY = pos.y + boundingBox.maxY();
		float worldMinZ = pos.z + boundingBox.minZ();
		float worldMaxZ = pos.z + boundingBox.maxZ();

		int minBlockX = (int) Math.floor(worldMinX);
		int maxBlockX = (int) Math.floor(worldMaxX);
		int minBlockY = (int) Math.floor(worldMinY);
		int maxBlockY = (int) Math.floor(worldMaxY);
		int minBlockZ = (int) Math.floor(worldMinZ);
		int maxBlockZ = (int) Math.floor(worldMaxZ);

		for (int x = minBlockX; x <= maxBlockX; x++) {
			for (int y = minBlockY; y <= maxBlockY; y++) {
				for (int z = minBlockZ; z <= maxBlockZ; z++) {
					Block block = world.getBlockAt(x, y, z);
					if (block != null && !block.isAir()) {
						if (worldMinX < x + 1 && worldMaxX > x &&
								worldMinY < y + 1 && worldMaxY > y &&
								worldMinZ < z + 1 && worldMaxZ > z) {

							if (velX > 0) {
								pos.x = x - boundingBox.maxX();
							} else {
								pos.x = (x + 1) - boundingBox.minX();
							}
							velocity.x = 0;
							return;
						}
					}
				}
			}
		}
	}

	private void moveZ(float velZ) {
		pos.z += velZ;

		float worldMinX = pos.x + boundingBox.minX();
		float worldMaxX = pos.x + boundingBox.maxX();
		float worldMinY = pos.y + boundingBox.minY();
		float worldMaxY = pos.y + boundingBox.maxY();
		float worldMinZ = pos.z + boundingBox.minZ();
		float worldMaxZ = pos.z + boundingBox.maxZ();

		int minBlockX = (int) Math.floor(worldMinX);
		int maxBlockX = (int) Math.floor(worldMaxX);
		int minBlockY = (int) Math.floor(worldMinY);
		int maxBlockY = (int) Math.floor(worldMaxY);
		int minBlockZ = (int) Math.floor(worldMinZ);
		int maxBlockZ = (int) Math.floor(worldMaxZ);

		for (int x = minBlockX; x <= maxBlockX; x++) {
			for (int y = minBlockY; y <= maxBlockY; y++) {
				for (int z = minBlockZ; z <= maxBlockZ; z++) {
					Block block = world.getBlockAt(x, y, z);
					if (block != null && !block.isAir()) {
						if (worldMinX < x + 1 && worldMaxX > x &&
								worldMinY < y + 1 && worldMaxY > y &&
								worldMinZ < z + 1 && worldMaxZ > z) {

							if (velZ > 0) {
								pos.z = z - boundingBox.maxZ();
							} else {
								pos.z = (z + 1) - boundingBox.minZ();
							}
							velocity.z = 0;
							return;
						}
					}
				}
			}
		}
	}
}

