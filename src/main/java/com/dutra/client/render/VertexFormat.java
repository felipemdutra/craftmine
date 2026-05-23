package com.dutra.client.render;

import static org.lwjgl.opengl.GL33.*;

import java.util.List;

public class VertexFormat {
	public enum DrawMode {
		TRIANGLES,
	}

	private final DrawMode mode;
	private final List<VertexFormatElement> elements;

	public VertexFormat(List<VertexFormatElement> elements, DrawMode mode) {
		this.elements = elements;
		this.mode = mode;
	}

	public DrawMode getDrawMode() {
		return mode;
	}

	public int getVertexSizeBytes() {
		int total = 0;
		for (VertexFormatElement e : elements) {
			total += e.getSizeBytes();
		}

		return total;
	}

	public void setupState() {
		int stride = 0;
		long offset = 0;

		for (VertexFormatElement e : elements) {
			stride += e.getSizeBytes();
		}

		for (int i = 0; i < elements.size(); ++i) {
			VertexFormatElement e = elements.get(i);
			System.out.println("Settings up state for " + e.getType().name() + " at index " + i);
			if (e.getGlType() == GL_INT || e.getGlType() == GL_UNSIGNED_INT) {
				glVertexAttribIPointer(i, e.getComponentCount(), e.getGlType(), stride, offset);
			} else {
				glVertexAttribPointer(i, e.getComponentCount(), e.getGlType(), e.getType() == VertexFormatElement.Type.COLOR, stride, offset);
			}

			glEnableVertexAttribArray(i);
			offset += e.getSizeBytes();
		}
	}
}
