package com.dutra.client.render;

import com.dutra.client.gl.ShaderProgram;

import static org.lwjgl.opengl.GL33.*;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;

import java.nio.FloatBuffer;

import org.jetbrains.annotations.Nullable;

public class RenderSystem {
	private static final FloatBuffer MAT4_BUFFER = BufferUtils.createFloatBuffer(16);
	private static @Nullable ShaderProgram activeShader;

	public static void initRendering() {
		GL.createCapabilities();
	}

	public static void clearColor(float r, float g, float b, float a) {
		glClearColor(r, g, b, a);
	}

	public static void clear(int mask) {
		glClear(mask);
	}

	public static void enableDepthTesting() {
		glEnable(GL_DEPTH_TEST);
	}

	public static void onFramebufferSizeChanged(int w, int h) {
		glViewport(0, 0, w, h);
	}

	public static void drawArrays(int mode, int first, int count) {
		glDrawArrays(mode, first, count);
	}

	public static void drawElements(int mode, int count, int type, long indices) {
		glDrawElements(mode, count, type, indices);
	}

	public static void uploadProjectionMatrix(Matrix4f projection) {
		if (activeShader != null) {
			MAT4_BUFFER.clear();
			projection.get(MAT4_BUFFER);
			glUniformMatrix4fv(glGetUniformLocation(activeShader.getGlRef(), "projectionMatrix"), false, MAT4_BUFFER);
		}
	}

	public static void uploadViewMatrix(Matrix4f view) {
		if (activeShader != null) {
			MAT4_BUFFER.clear();
			view.get(MAT4_BUFFER);
			glUniformMatrix4fv(glGetUniformLocation(activeShader.getGlRef(), "viewMatrix"), false, MAT4_BUFFER);
		}
	}

	public static void uploadModelMatrix(Matrix4f model) {
		if (activeShader != null) {
			MAT4_BUFFER.clear();
			model.get(MAT4_BUFFER);
			glUniformMatrix4fv(glGetUniformLocation(activeShader.getGlRef(), "modelMatrix"), false, MAT4_BUFFER);
		}
	}

	public static void setActiveShader(@Nullable ShaderProgram shader) {
		activeShader = shader;

		if (activeShader != null) {
			activeShader.use();
		}
	}

	public static ShaderProgram getActiveShader() {
		return activeShader;
	}
}
