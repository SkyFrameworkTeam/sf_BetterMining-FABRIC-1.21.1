package com.skyframework.bettermining.enchantment;

import com.skyframework.bettermining.BetterMiningMod;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Both enchantments are pure data (data/bettermining/enchantment/*.json): no effect components,
 * no Java bootstrap. Their behaviour lives in {@link com.skyframework.bettermining.mining.VeinMiner}
 * and the Smelting Touch mixin.
 */
public final class ModEnchantments {
	public static final RegistryKey<Enchantment> VEIN_MINER = key("vein_miner");
	public static final RegistryKey<Enchantment> SMELTING_TOUCH = key("smelting_touch");

	private ModEnchantments() {
	}

	/** Level of {@code key} on {@code stack} in {@code world}. 0 if absent or the stack is empty. */
	public static int getLevel(World world, RegistryKey<Enchantment> key, ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		return world.getRegistryManager()
				.get(RegistryKeys.ENCHANTMENT)
				.getEntry(key)
				.map(entry -> EnchantmentHelper.getLevel(entry, stack))
				.orElse(0);
	}

	private static RegistryKey<Enchantment> key(String path) {
		return RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(BetterMiningMod.MOD_ID, path));
	}
}
