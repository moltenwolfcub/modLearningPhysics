package com.moltenwolfcub.physics.client;

import com.moltenwolfcub.physics.Menus;
import com.moltenwolfcub.physics.client.screens.IoniserScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class PhysicsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(Menus.IONISER, IoniserScreen::new);
	}
}