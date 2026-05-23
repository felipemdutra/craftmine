package com.dutra.world;

import org.joml.Vector3i;

public class Block {
	public enum Face {
		RIGHT(new Vector3i(1, 0, 0)),
		LEFT(new Vector3i(-1, 0, 0)),
		TOP(new Vector3i(0, 1, 0)),
		BOTTOM(new Vector3i(0, -1, 0)),
		FRONT(new Vector3i(0, 0, 1)),
		BACK(new Vector3i(0, 0, -1));

		public final Vector3i normal;

		Face(Vector3i normal) {
			this.normal = normal;
		}
	}

	private static byte nextId = 0;

	private final byte id = nextId++;
	private final boolean air;

	public Block() {
		air = false;
	}

	public Block(boolean air) {
		this.air = air;
	}

	public boolean isAir() {
		return air;
	}

	public byte getId() {
		return id;
	}
}
