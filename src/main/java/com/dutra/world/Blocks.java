package com.dutra.world;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class Blocks {
	private static final Map<Byte, Block> idToBlockMap = new HashMap<>();

	public static final Block AIR = register(new Block(true));
	public static final Block GRASS = register(new Block());
	public static final Block STONE = register(new Block());
	public static final Block WOODEN_PLANKS = register(new Block());

	private static Block register(Block block) {
		idToBlockMap.put(block.getId(), block);
		return block;
	}

	public static @Nullable Block getBlock(byte id) {
		return idToBlockMap.get(id);
	}
}
