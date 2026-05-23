package com.dutra.client.util;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFWCharModsCallbackI;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWKeyCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;

import static org.lwjgl.glfw.GLFW.*;

public class Input {
	public static boolean isKeyPressed(Window window, int code) {
		return glfwGetKey(window.getHandle(), code) == GLFW_PRESS;
	}

	public static boolean isMouseButtonPressed(Window window, int code) {
		return glfwGetMouseButton(window.getHandle(), code) == GLFW_PRESS;
	}

	public static void setKeyboardCallbacks(Window window, @Nullable GLFWKeyCallbackI keyCallback,
											@Nullable GLFWCharModsCallbackI charModsCallback)  {
		glfwSetKeyCallback(window.getHandle(), keyCallback);
		glfwSetCharModsCallback(window.getHandle(), charModsCallback);
	}

	public static void setMouseCallbacks(Window window, @Nullable GLFWCursorPosCallbackI cursorPosCallback,
										 @Nullable GLFWMouseButtonCallbackI mouseButtonCallback) {
		glfwSetCursorPosCallback(window.getHandle(), cursorPosCallback);
		glfwSetMouseButtonCallback(window.getHandle(), mouseButtonCallback);
	}

	public static void setCursorParameters(Window window, int inputModeValue, double x, double y) {
		glfwSetCursorPos(window.getHandle(), x, y);
		glfwSetInputMode(window.getHandle(), GLFW_CURSOR, inputModeValue);
	}
}
