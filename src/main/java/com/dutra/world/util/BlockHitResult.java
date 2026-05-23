package com.dutra.world.util;

import com.dutra.world.Block;
import org.joml.Vector3i;

public record BlockHitResult(boolean hit, Block blockHit, Vector3i blockPos, Block.Face faceHit) {
}
