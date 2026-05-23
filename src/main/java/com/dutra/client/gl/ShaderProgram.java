package com.dutra.client.gl;

import org.lwjgl.opengl.GL33;

import java.security.InvalidParameterException;

public class ShaderProgram implements AutoCloseable {
	private static final int MAX_INFO_LOG_LENGTH = 512;
	private final int glRef;

	protected ShaderProgram(int glRef) {
		this.glRef = glRef;
	}

	public static ShaderProgram create(Shader vertexShader, Shader fragmentShader) {
		if (!vertexShader.isCompiledShader() || !fragmentShader.isCompiledShader()) {
			throw new InvalidParameterException("Failed to create shader program: invalid shaders");
		}

		int handle = GL33.glCreateProgram();

		GL33.glAttachShader(handle, vertexShader.getGlRef());
		GL33.glAttachShader(handle, fragmentShader.getGlRef());

		GL33.glLinkProgram(handle);

		int[] success = new int[1];
		GL33.glGetProgramiv(handle, GL33.GL_LINK_STATUS, success);
		if (success[0] != GL33.GL_TRUE) {
			String infoLog = GL33.glGetProgramInfoLog(handle, MAX_INFO_LOG_LENGTH);
			GL33.glDeleteProgram(handle);
			throw new RuntimeException("Failed to link shader program: " + infoLog);
		}

		return new ShaderProgram(handle);
	}

	public int getGlRef() {
		return glRef;
	}

	@Override
	public void close() {
		GL33.glDeleteProgram(this.glRef);
	}

	public void use() {
		GL33.glUseProgram(this.glRef);
	}
}
