package com.skyframework.bettermining.enchantment;

import com.skyframework.bettermining.ModTags;
import com.skyframework.bettermining.config.BetterMiningConfig;

import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Smelting Touch: ore drops come out as their furnace-smelted result, as if they had gone through
 * a furnace. Applied by {@link com.skyframework.bettermining.mixin.BlockDroppedStacksMixin}, which
 * rewrites the drop list of any broken block in {@code #bettermining:smelting_touch_targets} when
 * the breaking tool carries this enchantment (and not Silk Touch — already enforced by the
 * enchantment's own exclusive_set, checked again here defensively).
 */
public final class SmeltingTouch {
	private SmeltingTouch() {
	}

	public static boolean appliesTo(ServerWorld world, BlockState state, ItemStack tool) {
		if (!BetterMiningConfig.get().smeltingTouchEnabled) {
			return false;
		}
		if (!state.isIn(ModTags.Blocks.SMELTING_TOUCH_TARGETS)) {
			return false;
		}
		if (ModEnchantments.getLevel(world, ModEnchantments.SMELTING_TOUCH, tool) <= 0) {
			return false;
		}
		return ModEnchantments.getLevel(world, net.minecraft.enchantment.Enchantments.SILK_TOUCH, tool) <= 0;
	}

	/** Replaces every stack in {@code drops} with its furnace-smelted equivalent, same total count. */
	public static List<ItemStack> smelt(ServerWorld world, List<ItemStack> drops) {
		List<ItemStack> smelted = new ArrayList<>(drops.size());
		for (ItemStack stack : drops) {
			addSmelted(world, stack, smelted);
		}
		return smelted;
	}

	private static void addSmelted(ServerWorld world, ItemStack stack, List<ItemStack> out) {
		SingleStackRecipeInput input = new SingleStackRecipeInput(stack);
		Optional<RecipeEntry<SmeltingRecipe>> recipe = world.getRecipeManager().getFirstMatch(RecipeType.SMELTING, input, world);
		if (recipe.isEmpty()) {
			out.add(stack);
			return;
		}
		ItemStack result = recipe.get().value().craft(input, world.getRegistryManager());
		if (result.isEmpty()) {
			out.add(stack);
			return;
		}
		int total = result.getCount() * stack.getCount();
		while (total > 0) {
			int count = Math.min(total, result.getMaxCount());
			out.add(result.copyWithCount(count));
			total -= count;
		}
	}
}
