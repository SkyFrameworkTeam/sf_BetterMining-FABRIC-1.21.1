package com.skyframework.bettermining.mining;

import com.skyframework.bettermining.ModTags;
import com.skyframework.bettermining.config.BetterMiningConfig;
import com.skyframework.bettermining.enchantment.ModEnchantments;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Vein Miner: breaking an ore while sneaking also breaks the same block connected to it (faces,
 * edges and corners, i.e. the 26 neighbours), up to a per-level number of EXTRA blocks (the mined
 * block is not counted). Gated by the Vein Miner enchantment on the mining hand's tool.
 *
 * <p>Skips entirely while {@link BlockBreaker} is already breaking extra blocks for this player,
 * so those blocks' own break events can't trigger a nested vein mine.
 */
public final class VeinMiner {
	private VeinMiner() {
	}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register(VeinMiner::onBlockBroken);
	}

	private static void onBlockBroken(World world, PlayerEntity player, BlockPos origin, BlockState originState, BlockEntity blockEntity) {
		if (!(world instanceof ServerWorld serverWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) {
			return;
		}
		BetterMiningConfig config = BetterMiningConfig.get();
		if (!config.veinMinerEnabled || BlockBreaker.isBreaking(serverPlayer)) {
			return;
		}
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		if (config.veinMinerRequireSneaking && !player.isSneaking()) {
			return;
		}

		ItemStack tool = player.getMainHandStack();
		int enchantLevel = ModEnchantments.getLevel(serverWorld, ModEnchantments.VEIN_MINER, tool);
		if (enchantLevel <= 0) {
			return;
		}
		if (!isVeinBlock(originState, config)) {
			return;
		}
		if (originState.isToolRequired() && !tool.isSuitableFor(originState)) {
			return;
		}

		int extraBlocks = config.veinMinerExtraBlocks(enchantLevel);
		if (extraBlocks > 0) {
			BlockBreaker.breakBlocks(serverPlayer, tool, findVein(serverWorld, origin, originState.getBlock(), extraBlocks));
		}
	}

	private static boolean isVeinBlock(BlockState state, BetterMiningConfig config) {
		if (BlockMatcher.matchesAny(state, config.veinMinerBlockedBlocks)) {
			return false;
		}
		return state.isIn(ModTags.Blocks.VEIN_MINER_TARGETS) || BlockMatcher.matchesAny(state, config.veinMinerAllowedBlocks);
	}

	/** Breadth-first search, so the closest blocks are broken first. Does not include {@code origin}. */
	private static List<BlockPos> findVein(ServerWorld world, BlockPos origin, Block block, int max) {
		List<BlockPos> vein = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);

		while (!queue.isEmpty() && vein.size() < max) {
			BlockPos current = queue.poll();
			for (BlockPos next : BlockPos.iterate(current.add(-1, -1, -1), current.add(1, 1, 1))) {
				if (vein.size() >= max) {
					break;
				}
				BlockPos pos = next.toImmutable();
				if (!seen.add(pos) || !world.isChunkLoaded(pos)) {
					continue;
				}
				if (world.getBlockState(pos).isOf(block)) {
					vein.add(pos);
					queue.add(pos);
				}
			}
		}
		return vein;
	}
}
