package com.dutra.client.gl;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;
import static org.lwjgl.stb.STBImage.*;
import static org.lwjgl.opengl.GL33.*;

public class Texture implements AutoCloseable {
	private final int glRef;
	private final int width, height;

	protected Texture(int glRef, int width, int height) {
		this.glRef = glRef;
		this.width = width;
		this.height = height;
	}

	public void bind() {
		glActiveTexture(GL_TEXTURE0);
		glBindTexture(GL_TEXTURE_2D, glRef);
	}

	@Override
	public void close() {
		glDeleteTextures(glRef);
	}

	public static Texture create(String fileName) {
		int handle = glGenTextures();
		glActiveTexture(GL_TEXTURE0);
		glBindTexture(GL_TEXTURE_2D, handle);

		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

		IntBuffer width = BufferUtils.createIntBuffer(1);
		IntBuffer height = BufferUtils.createIntBuffer(1);
		IntBuffer nChannels = BufferUtils.createIntBuffer(1);
		stbi_set_flip_vertically_on_load(true);

		ByteBuffer pixels = stbi_load(fileName, width, height, nChannels, 0);

		if (pixels == null) {
			// Just throw for now. But keep in mind that this isn't really a program terminating error
			throw new RuntimeException("Failed to load texture image: " + fileName + ": " + stbi_failure_reason());
		}

		glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, width.get(0), height.get(0), 0, GL_RGBA, GL_UNSIGNED_BYTE, pixels);
		stbi_image_free(pixels);

		glBindTexture(GL_TEXTURE_2D, 0);

		return new Texture(handle, width.get(0), height.get(0));
	}
}
