package com.skyframework.bettermining.mining;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared "break extra blocks as if the player mined them" logic for multi-block enchantments
 * (Vein Miner).
 *
 * <p>Every block goes through {@code ServerPlayerInteractionManager#tryBreakBlock}, exactly like a
 * normal break, so each one: fires {@code PlayerBlockBreakEvents} (protection mods can cancel the
 * BEFORE phase, and the block is then skipped), only drops items with the correct tool, costs
 * durability through {@code ItemStack#postMine} (Unbreaking applies), and rolls its loot table with
 * the real tool (Fortune, Silk Touch and the Smelting Touch mixin apply).
 */
public final class BlockBreaker {
	/** Durability that must be left after breaking an extra block, so the tool never breaks because of us. */
	private static final int RESERVED_DURABILITY = 1;

	/** Players whose extra blocks are being broken right now: their own break events must not trigger again. */
	private static final Set<UUID> BREAKING = ConcurrentHashMap.newKeySet();

	public static boolean isBreaking(ServerPlayerEntity player) {
		return BREAKING.contains(player.getUuid());
	}

	/**
	 * Breaks {@code positions} in order with {@code tool}, stopping early if the tool would break or is no
	 * longer in the main hand. Returns how many blocks were actually broken.
	 */
	public static int breakBlocks(ServerPlayerEntity player, ItemStack tool, Iterable<BlockPos> positions) {
		if (!BREAKING.add(player.getUuid())) {
			return 0;
		}
		int broken = 0;
		try {
			for (BlockPos pos : positions) {
				if (player.getMainHandStack() != tool || !canAffordOneMore(tool)) {
					break;
				}
				if (player.interactionManager.tryBreakBlock(pos)) {
					broken++;
				}
			}
		} finally {
			BREAKING.remove(player.getUuid());
		}
		return broken;
	}

	private static boolean canAffordOneMore(ItemStack tool) {
		if (!tool.isDamageable()) {
			return true;
		}
		int remaining = tool.getMaxDamage() - tool.getDamage();
		return remaining - 1 >= RESERVED_DURABILITY;
	}

	private BlockBreaker() {
	}
}
