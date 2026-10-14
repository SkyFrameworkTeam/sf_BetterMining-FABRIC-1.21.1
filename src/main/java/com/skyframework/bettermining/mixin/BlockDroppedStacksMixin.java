package com.skyframework.bettermining.mixin;

import com.skyframework.bettermining.enchantment.SmeltingTouch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * Smelting Touch hook: {@code Block.getDroppedStacks} is the shared point every normal block
 * break (the player's own click AND, through {@link com.skyframework.bettermining.mining.BlockBreaker},
 * every extra Vein Miner block) uses to compute its loot, already after the loot table's own
 * functions (Fortune's bonus included). Rewriting the list here covers both paths with one hook.
 */
@Mixin(Block.class)
public abstract class BlockDroppedStacksMixin {
	@Inject(method = "getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
	private static void bettermining$smeltingTouch(BlockState state, ServerWorld world, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack tool, CallbackInfoReturnable<List<ItemStack>> cir) {
		if (!SmeltingTouch.appliesTo(world, state, tool)) {
			return;
		}
		cir.setReturnValue(SmeltingTouch.smelt(world, cir.getReturnValue()));
	}
}
