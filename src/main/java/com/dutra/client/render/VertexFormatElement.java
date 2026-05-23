package com.dutra.client.render;

import static org.lwjgl.opengl.GL33.*;

public class VertexFormatElement {
	public enum Type {
		POSITION,
		COLOR,
		UV,
		TEXTURE,
	}

	public enum ComponentType {
		FLOAT,
		UINT,
		INT,
	}

	private final Type type;
	private final ComponentType componentType;
	private final int componentCount;

	public VertexFormatElement(Type type, ComponentType componentType, int componentCount) {
		this.type = type;
		this.componentType = componentType;
		this.componentCount = componentCount;
	}

	public int getComponentCount() {
		return componentCount;
	}

	public int getGlType() {
		switch (componentType) {
			case INT -> {
				return GL_INT;
			}

			case UINT -> {
				return GL_UNSIGNED_INT;
			}

			case FLOAT -> {
				return GL_FLOAT;
			}

			default -> throw new IllegalStateException("Invalid GL type for vertex format element");
		}
	}

	public Type getType() {
		return this.type;
	}

	public int getSizeBytes() {
		int componentSize = 0;
		switch (componentType) {
			case UINT, INT -> componentSize = Integer.BYTES;
			case FLOAT -> componentSize = Float.BYTES;
			default -> throw new IllegalStateException("Invalid component type");
		}

		return componentSize * componentCount;
	}
}
