package com.dutra.client.gl;

import org.lwjgl.opengl.GL33;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidParameterException;

public class Shader {
	public enum Type {
		VERTEX,
		FRAGMENT,
	}

	private static final int MAX_INFO_LOG_LENGTH = 512;
	private final int glRef;
	private final Type type;

	protected Shader(int glRef, Type type) {
		this.glRef = glRef;
		this.type = type;
	}

	public static Shader createFromResource(Type type, Path filePath) {
		int glType;
		switch (type) {
			case VERTEX -> glType = GL33.GL_VERTEX_SHADER;
			case FRAGMENT -> glType = GL33.GL_FRAGMENT_SHADER;
			default -> throw new InvalidParameterException("Failed to create shader: invalid type");
		}

		String content;

		try {
			content = Files.readString(filePath);
		} catch (IOException e) {
			throw new RuntimeException("Failed to read shader file " + filePath.toString() + ": " + e);
		}

		int glRef = GL33.glCreateShader(glType);

		GL33.glShaderSource(glRef, content);

		int[] success = new int[1];
		GL33.glCompileShader(glRef);
		GL33.glGetShaderiv(glRef, GL33.GL_COMPILE_STATUS, success);

		if (success[0] != GL33.GL_TRUE) {
			String infoLog = GL33.glGetShaderInfoLog(glRef);
			GL33.glDeleteShader(glRef);
			throw new RuntimeException("Failed to compile shader: " + infoLog);
		}

		return new Shader(glRef, type);
	}

	public void release() {
		if (GL33.glIsShader(this.glRef)) {
			GL33.glDeleteShader(this.glRef);
		}
	}

	public boolean isCompiledShader() {
		return GL33.glIsShader(this.glRef);
	}

	public int getGlRef() {
		return this.glRef;
	}

	public Type getType() {
		return this.type;
	}
}
