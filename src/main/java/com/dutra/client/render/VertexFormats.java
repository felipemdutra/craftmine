package com.dutra.client.render;

import java.util.List;

public class VertexFormats {
	public static final VertexFormatElement POSITION_ELEMENT;
	public static final VertexFormatElement COLOR_ELEMENT;
	public static final VertexFormatElement TEXTURE_ELEMENT;
	public static final VertexFormatElement UV_ELEMENT;

	public static final VertexFormat POSITION_COLOR;
	public static final VertexFormat POSITION_TEXTURE;

	static {
		POSITION_ELEMENT = new VertexFormatElement(VertexFormatElement.Type.POSITION, VertexFormatElement.ComponentType.FLOAT, 3);
		COLOR_ELEMENT = new VertexFormatElement(VertexFormatElement.Type.COLOR, VertexFormatElement.ComponentType.FLOAT, 3);
		TEXTURE_ELEMENT = new VertexFormatElement(VertexFormatElement.Type.TEXTURE, VertexFormatElement.ComponentType.INT, 1);
		UV_ELEMENT = new VertexFormatElement(VertexFormatElement.Type.UV, VertexFormatElement.ComponentType.FLOAT, 2);

		POSITION_COLOR = new VertexFormat(List.of(POSITION_ELEMENT, COLOR_ELEMENT), VertexFormat.DrawMode.TRIANGLES);
		POSITION_TEXTURE = new VertexFormat(List.of(POSITION_ELEMENT, UV_ELEMENT, TEXTURE_ELEMENT), VertexFormat.DrawMode.TRIANGLES);
	}
}
