package com.dutra.client.render;

import com.dutra.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class Camera {
	public static final Vector3f WORLD_UP = new Vector3f(0, 1, 0);

	private final Vector3f pos = new Vector3f();
	private @Nullable Entity focusedEntity = null;

	private float pitch;
	private float yaw;

	public Camera() {
	}

	public void update(@Nullable Entity focusedEntity, float partialTicks) {
		if (focusedEntity != null) {
			this.focusedEntity = focusedEntity;
			setRotation(focusedEntity.getYaw(), focusedEntity.getPitch());
			setPosition(focusedEntity.getInterpolatedX(partialTicks), focusedEntity.getInterpolatedY(partialTicks) + focusedEntity.getEyeLevel(), focusedEntity.getInterpolatedZ(partialTicks));
		}
	}

	private void moveBy(Vector3f movement) {
		setPosition(movement.x + getPosition().x, movement.y + getPosition().y, movement.z + getPosition().z);
	}

	private void setPosition(float x, float y, float z) {
		pos.set(x, y, z);
	}

	private void setPosition(Vector3f pos) {
		setPosition(pos.x, pos.y, pos.z);
	}

	public float getYaw() {
		return yaw;
	}

	public float getPitch() {
		return pitch;
	}

	public Vector3f getPosition() {
		return pos;
	}

	private void setRotation(float yaw, float pitch) {
		this.yaw = yaw;
		this.pitch = pitch;
	}

	public @Nullable Entity getFocusedEntity() {
		return focusedEntity;
	}
}
