package com.moltenwolfcub.physics;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Physics implements ModInitializer {
	public static final String MOD_ID = "physics";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initialising physics mod");
		Items.initialize();
		Blocks.initialize();
		Menus.initialize();
		Recipes.initialize();
		DataComponents.initialize();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
