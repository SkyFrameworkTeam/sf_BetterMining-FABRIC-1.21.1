package com.skyframework.bettermining;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

/** All tags can be extended from a datapack with {@code "replace": false}. */
public final class ModTags {
	public static final class Blocks {
		/** Blocks Vein Miner may break (ores). Further tuned by the allowed/blocked lists in the config. */
		public static final TagKey<Block> VEIN_MINER_TARGETS = TagKey.of(RegistryKeys.BLOCK, Identifier.of(BetterMiningMod.MOD_ID, "vein_miner_targets"));
		/** Blocks whose drops Smelting Touch smelts (ores). */
		public static final TagKey<Block> SMELTING_TOUCH_TARGETS = TagKey.of(RegistryKeys.BLOCK, Identifier.of(BetterMiningMod.MOD_ID, "smelting_touch_targets"));

		private Blocks() {
		}
	}

	public static final class Items {
		public static final TagKey<Item> VEIN_MINER_ENCHANTABLE = TagKey.of(RegistryKeys.ITEM, Identifier.of(BetterMiningMod.MOD_ID, "enchantable/vein_miner"));
		public static final TagKey<Item> SMELTING_TOUCH_ENCHANTABLE = TagKey.of(RegistryKeys.ITEM, Identifier.of(BetterMiningMod.MOD_ID, "enchantable/smelting_touch"));

		private Items() {
		}
	}

	private ModTags() {
	}
}
