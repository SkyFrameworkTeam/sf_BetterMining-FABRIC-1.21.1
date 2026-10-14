package com.skyframework.bettermining.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.skyframework.bettermining.BetterMiningMod;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Plain JSON config at config/bettermining.json. Loaded once and cached; any field missing from
 * an existing file (e.g. after an update adds a new option) falls back to its default here, and
 * the merged result is written straight back so the file on disk always reflects what's active.
 */
public final class BetterMiningConfig {
	public boolean veinMinerEnabled = true;
	public boolean veinMinerRequireSneaking = true;
	/** Extra connected blocks broken per Vein Miner level, NOT counting the one the player mined. */
	public int veinMinerExtraBlocksLevel1 = 3;
	public int veinMinerExtraBlocksLevel2 = 6;
	public int veinMinerExtraBlocksLevel3 = 12;
	/** Extra blocks Vein Miner may break besides #bettermining:vein_miner_targets. Ids or "#tag" entries. */
	public List<String> veinMinerAllowedBlocks = List.of();
	/** Blocks Vein Miner must never break, even if they match the tag or the allowed list. */
	public List<String> veinMinerBlockedBlocks = List.of();

	public boolean smeltingTouchEnabled = true;

	private static BetterMiningConfig instance;

	private BetterMiningConfig() {
	}

	public static BetterMiningConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	/** Extra blocks Vein Miner may break at {@code level} (clamped to the max level, 3), not counting the mined block. */
	public int veinMinerExtraBlocks(int level) {
		return switch (Math.min(Math.max(level, 1), 3)) {
			case 1 -> veinMinerExtraBlocksLevel1;
			case 2 -> veinMinerExtraBlocksLevel2;
			default -> veinMinerExtraBlocksLevel3;
		};
	}

	private static BetterMiningConfig load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("bettermining.json");
		Gson gson = new GsonBuilder().setPrettyPrinting().create();

		BetterMiningConfig config = null;
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				config = gson.fromJson(reader, BetterMiningConfig.class);
			} catch (IOException e) {
				BetterMiningMod.LOGGER.warn("No se pudo leer config/bettermining.json, usando valores por defecto.", e);
			}
		}
		if (config == null) {
			config = new BetterMiningConfig();
		}

		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				gson.toJson(config, writer);
			}
		} catch (IOException e) {
			BetterMiningMod.LOGGER.warn("No se pudo escribir config/bettermining.json.", e);
		}

		return config;
	}
}
