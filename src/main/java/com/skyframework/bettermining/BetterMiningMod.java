package com.skyframework.bettermining;

import com.skyframework.bettermining.config.BetterMiningConfig;
import com.skyframework.bettermining.mining.VeinMiner;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BetterMiningMod implements ModInitializer {
	public static final String MOD_ID = "bettermining";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BetterMiningConfig.get();
		VeinMiner.register();

		LOGGER.info("BetterMining initialized.");
	}
}
