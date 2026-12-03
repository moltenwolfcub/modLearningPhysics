package com.moltenwolfcub.physics;

import com.moltenwolfcub.physics.block.IoniserMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class Menus {
    public static final MenuType<IoniserMenu> IONISER = register("ioniser", IoniserMenu::new);

    public static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> constructor) {
        return Registry.register(BuiltInRegistries.MENU, Physics.id(name), new MenuType<>(constructor, FeatureFlagSet.of()));
    }

    public static void initialize() {
    }
}
