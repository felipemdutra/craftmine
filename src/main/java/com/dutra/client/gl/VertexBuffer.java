package com.dutra.client.gl;

import static org.lwjgl.opengl.GL33.*;

import com.dutra.client.render.RenderSystem;
import com.dutra.client.render.VertexFormat;
import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;

public class VertexBuffer implements AutoCloseable {
	public enum Usage {
		STATIC,
		DYNAMIC
	}

	private final VertexFormat format;
	private final Usage usage;
	private final int vao, vbo, ebo;
	private int indexCount;

	public VertexBuffer(VertexFormat format, Usage usage) {
		this.format = format;
		this.usage = usage;

		vao = glGenVertexArrays();
		vbo = glGenBuffers();
		ebo = glGenBuffers();

		glBindVertexArray(vao);
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);

		this.format.setupState();

		glBindVertexArray(0);
	}

	public VertexFormat getFormat() {
		return format;
	}

	@Override
	public void close() {
		glDeleteBuffers(ebo);
		glDeleteBuffers(vbo);
		glDeleteVertexArrays(vao);
	}

	public void draw() {
		int glMode;
		switch (format.getDrawMode()) {
			case TRIANGLES -> glMode = GL_TRIANGLES;
			default -> throw new IllegalStateException("Invalid draw mode");
		}

		glBindVertexArray(vao);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
		RenderSystem.drawElements(glMode, indexCount, GL_UNSIGNED_INT, 0L);
	}

	public void upload(@NotNull ByteBuffer verticesData, int[] indicesData) {
		indexCount = indicesData.length;
		int glUsage = usage == Usage.STATIC ? GL_STATIC_DRAW : GL_DYNAMIC_DRAW;

		glBindVertexArray(vao);
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);

		long vertexSize = verticesData.remaining();
		long indexSize = (long) indicesData.length * Integer.BYTES;

		if (usage == Usage.DYNAMIC) {
			glBufferData(GL_ARRAY_BUFFER, vertexSize, glUsage);
			glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexSize, glUsage);
			glBufferSubData(GL_ARRAY_BUFFER, 0, verticesData);
			glBufferSubData(GL_ELEMENT_ARRAY_BUFFER, 0, indicesData);
		} else {
			glBufferData(GL_ARRAY_BUFFER, verticesData, glUsage);
			glBufferData(GL_ELEMENT_ARRAY_BUFFER, indicesData, glUsage);
		}

		glBindVertexArray(0);
	}
}
