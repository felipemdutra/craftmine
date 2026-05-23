package com.dutra.entity;

import com.dutra.world.World;
import org.joml.Vector3f;

public abstract class Entity {
	protected static final float DEFAULT_EYE_LEVEL = 1.2f;
	protected static final float DEFAULT_SPEED = 5;
	protected static final float JUMP_VELOCITY = 0.50f;
	protected static final float GROUND_FRICTION = 0.7f;
	protected static final float AIR_RESISTANCE = 0.8f;
	protected static final double GRAVITY_PER_TICK = 0.08;
	protected boolean onGround;
	protected final Vector3f pos;
	protected final Vector3f velocity;
	protected float pitch;
	protected float yaw;
	protected float lastX;
	protected float lastY;
	protected float lastZ;
	private float speed = DEFAULT_SPEED;
	protected final World world;
	protected float eyeLevel = DEFAULT_EYE_LEVEL;

	public Entity(World world) {
		this.pos = new Vector3f();
		this.velocity = new Vector3f();
		this.yaw = -90.0f;
		this.pitch = 0;
		this.world = world;
	}

	public float getEyeLevel() {
		return eyeLevel;
	}

	public float getSpeed() {
		return speed;
	}

	public void setSpeed(float speed) {
		this.speed = speed;
	}

	public float getPitch() {
		return pitch;
	}

	public float getYaw() {
		return yaw;
	}

	public Vector3f getPos() {
		return pos;
	}

	protected void setPitch(float pitch) {
		this.pitch = pitch;
	}

	protected void setYaw(float yaw) {
		this.yaw = yaw;
	}

	protected void setPos(float x, float y, float z) {
		this.pos.set(x, y, z);
	}

	protected void setPos(Vector3f pos) {
		setPos(pos.x, pos.y, pos.z);
	}

	public Vector3f getVelocity() {
		return velocity;
	}

	public void applyVelocity(float x, float y, float z) {
		velocity.x += x;
		velocity.y += y;
		velocity.z += z;
	}

	public abstract void tick();

	public void changeLookDirection(float deltaX, float deltaY) {
		setPitch(getPitch() + deltaY * 0.15f);
		setYaw(getYaw() + deltaX * 0.15f);
		setPitch((float) Math.clamp(getPitch(), -89.9, 89.9));
	}

	public float getInterpolatedX(float partialTicks) {
		return lastX + (pos.x - lastX) * partialTicks;
	}

	public float getInterpolatedY(float partialTicks) {
		return lastY + (pos.y - lastY) * partialTicks;
	}

	public float getInterpolatedZ(float partialTicks) {
		return lastZ + (pos.z - lastZ) * partialTicks;
	}

	public void jump() {
		if (onGround) {
			if (!(this instanceof PlayerEntity) || !((PlayerEntity)this).isNoClipping()) {
				velocity.y = JUMP_VELOCITY;
			}
		}
	}

	public boolean isOnGround() {
		return onGround;
	}

	protected void setOnGround(boolean onGround) {
		this.onGround = onGround;
	}

	protected void applyGravity() {
		if (this instanceof PlayerEntity) {
			if (((PlayerEntity) this).isNoClipping()) {
				return;
			}
		}

		if (velocity.y >= -1) {
			velocity.y -= (float) GRAVITY_PER_TICK;
		}
	}
}
