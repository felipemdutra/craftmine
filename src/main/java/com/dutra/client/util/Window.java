package com.dutra.client.util;

import com.dutra.client.render.RenderSystem;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.*;

public class Window {
	private final long handle;

	private int width;
	private int height;
	private int framebufferWidth;
	private int framebufferHeight;

	public Window(int width, int height, String title) {
		if (width <= 0 || height <= 0) {
			throw new IllegalArgumentException("Window's width and height must be greater than 0");
		}

		if (!glfwInit()) {
			throw new RuntimeException("Failed to initialize GLFW");
		}

		glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
		glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
		glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);

		handle = glfwCreateWindow(width, height, title, NULL, NULL);
		if (handle == NULL) {
			throw new RuntimeException("Failed to create GLFW window");
		}

		glfwSetFramebufferSizeCallback(handle, this::onFramebufferSizeChanged);
		glfwSetWindowSizeCallback(handle, this::onWindowSizeChanged);

		glfwMakeContextCurrent(handle);

		this.width = width;
		this.height = height;
	}

	public void setVsync(boolean vsync) {
		glfwSwapInterval(vsync ? 1 : 0);
	}

	public void onWindowSizeChanged(long handle, int w, int h) {
		width = w;
		height = h;
	}

	public void onFramebufferSizeChanged(long handle, int w, int h) {
		framebufferWidth = w;
		framebufferHeight = h;

		RenderSystem.onFramebufferSizeChanged(w, h);
	}

	public boolean shouldClose() {
		return glfwWindowShouldClose(handle);
	}

	public int getFramebufferWidth() {
		return framebufferWidth;
	}

	public int getFramebufferHeight() {
		return framebufferHeight;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public void swapBuffers() {
		glfwPollEvents();
		glfwSwapBuffers(handle);
		glfwPollEvents();
	}

	public long getHandle() {
		return handle;
	}
}
