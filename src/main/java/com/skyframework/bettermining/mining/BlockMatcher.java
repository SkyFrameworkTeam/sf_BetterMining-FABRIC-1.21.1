package com.skyframework.bettermining.mining;

import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.List;

/** Matches a block against config entries that are block ids ("minecraft:obsidian") or tags ("#minecraft:logs"). */
public final class BlockMatcher {
	public static boolean matchesAny(BlockState state, List<? extends String> entries) {
		for (String entry : entries) {
			if (matches(state, entry)) {
				return true;
			}
		}
		return false;
	}

	private static boolean matches(BlockState state, String entry) {
		if (entry.startsWith("#")) {
			Identifier tagId = Identifier.tryParse(entry.substring(1));
			return tagId != null && state.isIn(TagKey.of(RegistryKeys.BLOCK, tagId));
		}
		Identifier blockId = Identifier.tryParse(entry);
		return blockId != null && Registries.BLOCK.getId(state.getBlock()).equals(blockId);
	}

	private BlockMatcher() {
	}
}
