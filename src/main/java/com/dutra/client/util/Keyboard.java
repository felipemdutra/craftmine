package com.dutra.client.util;

import com.dutra.client.CraftmineClient;

import static org.lwjgl.glfw.GLFW.*;

import com.dutra.client.render.Camera;
import org.joml.Vector3f;

public class Keyboard {
	private final Vector3f playerMovement;
	private final CraftmineClient client;

	public Keyboard(CraftmineClient client) {
		this.client = client;
		playerMovement = new Vector3f();
	}

	public void setup(Window window) {
		Input.setKeyboardCallbacks(window, this::onKeyPressed, null);
	}

	protected void onKeyPressed(long window, int key, int scancode, int action, int mods) {
		if (window != client.getWindow().getHandle()) {
			return;
		}

		if (action != GLFW_PRESS) {
			return;
		}

		// Do single action stuff here (e.g. opening a menu, etc.)
		if (key == GLFW_KEY_ESCAPE) {
			client.onEscapePressed();
		} else if (key == GLFW_KEY_N) {
			client.onNoClipButtonPressed();
		} else if (key == GLFW_KEY_SPACE) {
			client.onJumpPressed();
		}
	}

	public void handleMovementInput() {
		if (client.player == null) {
			return;
		}

		Window window = client.getWindow();

		Vector3f localMovement = new Vector3f(0.0f, 0.0f, 0.0f);

		if (Input.isKeyPressed(window, GLFW_KEY_W)) {
			localMovement.z -= 1;
		}
		if (Input.isKeyPressed(window, GLFW_KEY_S)) {
			localMovement.z += 1;
		}
		if (Input.isKeyPressed(window, GLFW_KEY_A)) {
			localMovement.x -= 1;
		}
		if (Input.isKeyPressed(window, GLFW_KEY_D)) {
			localMovement.x += 1;
		}

		if (localMovement.x != 0 || localMovement.z != 0) {
			localMovement.normalize();
		}

		float speed = client.player.getSpeed();

		Vector3f front = new Vector3f(0, 0, 0);
		front.x = (float) (Math.cos(Math.toRadians(client.player.getYaw())) * Math.cos(Math.toRadians(client.player.getPitch())));
		front.z = (float) (Math.sin(Math.toRadians(client.player.getYaw())) * Math.cos(Math.toRadians(client.player.getPitch())));
		front.normalize();

		Vector3f right = Camera.WORLD_UP.cross(front, new Vector3f()).normalize();

		playerMovement.zero();
		if (localMovement.z != 0) {
			playerMovement.add(front.mul(-localMovement.z * speed, new Vector3f()));
		}
		if (localMovement.x != 0) {
			playerMovement.add(right.mul(-localMovement.x * speed, new Vector3f()));
		}

		float acceleration = 0.02f;
		client.player.applyVelocity(playerMovement.x * acceleration, 0, playerMovement.z * acceleration);
	}
}
