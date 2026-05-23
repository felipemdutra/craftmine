package com.dutra.client.util;

import com.dutra.client.CraftmineClient;

import static org.lwjgl.glfw.GLFW.*;

public class Mouse {
	// Hardcode mouse settings for now
	private static final double MOUSE_SENS = 0.4;

	private final CraftmineClient client;
	private double cursorDeltaX;
	private double cursorDeltaY;
	private double x;
	private double y;
	private boolean cursorLocked;

	public Mouse(CraftmineClient client) {
		this.client = client;
	}

	public void setup(Window window) {
		Input.setMouseCallbacks(window, this::onCursorPosChanged, this::onMouseButtonPressed);

		lockCursor();
	}

	public void lockCursor() {
		cursorDeltaX = 0;
		cursorDeltaY = 0;
		x = client.getWindow().getWidth() * 0.5f;
		y = client.getWindow().getHeight() * 0.5f;
		Input.setCursorParameters(client.getWindow(), GLFW_CURSOR_DISABLED, x, y);
		cursorLocked = true;
	}

	public void unlockCursor() {
		Input.setCursorParameters(client.getWindow(), GLFW_CURSOR_NORMAL, client.getWindow().getWidth()*0.5f, client.getWindow().getHeight()*0.5f);
		cursorLocked = false;
	}

	public boolean isCursorLocked() {
		return cursorLocked;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	public double getCursorDeltaX() {
		return cursorDeltaX;
	}

	public double getCursorDeltaY() {
		return cursorDeltaY;
	}

	private void onCursorPosChanged(long window, double x, double y) {
		if (window != client.getWindow().getHandle()) {
			return;
		}

		cursorDeltaX += x - this.x;
		cursorDeltaY += y - this.y;
		this.x = x;
		this.y = y;
	}

	private void onMouseButtonPressed(long window, int button, int actions, int mods) {
		if (window != client.getWindow().getHandle()) {
			return;
		}

		// TODO: add input stuff here
		if (Input.isMouseButtonPressed(client.getWindow(), GLFW_MOUSE_BUTTON_LEFT)) {
			client.player.breakBlock();
		} else if (Input.isMouseButtonPressed(client.getWindow(), GLFW_MOUSE_BUTTON_MIDDLE)) {

		} else if (Input.isMouseButtonPressed(client.getWindow(), GLFW_MOUSE_BUTTON_RIGHT)) {
			client.player.placeBlock();
		}

		// Do client stuff here (e.g. activate a key binding action)
	}

	public void updateMouse() {
		if (!this.isCursorLocked()) {
			return;
		}

		// Weird mouse sensitivity algorithm can be found in Minecraft's decompiled
		// source code.
		double d = MOUSE_SENS * 0.6 + 0.2;
		double e = d * d * d;
		double f = e * 8.0;

		double newYaw = this.cursorDeltaX * f;
		double newPitch = -this.cursorDeltaY * f;

		this.cursorDeltaX = 0.0f;
		this.cursorDeltaY = 0.0f;

		client.player.changeLookDirection((float) newYaw, (float) newPitch);
	}
}
