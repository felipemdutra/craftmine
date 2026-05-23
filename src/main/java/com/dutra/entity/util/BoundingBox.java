package com.dutra.entity.util;

public record BoundingBox(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
	public float halfWidth() {
		return (maxX - minX) / 2;
	}

	public float halfLength() {
		return (maxZ - minZ) / 2;
	}
}
