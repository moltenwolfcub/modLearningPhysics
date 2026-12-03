package com.moltenwolfcub.physics;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class Items {
    public static ResourceKey<Item> createId(String name) {
        return ResourceKey.create(Registries.ITEM, Physics.id(name));
    }
    public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        Item item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }


    public static final ResourceKey<Item> ID_ELECTRON = createId("electron");
    public static final ResourceKey<Item> ID_IONISED_POWDER = createId("ionised_powder");
    public static final ResourceKey<CreativeModeTab> ID_CREATIVE_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Physics.id("physics_tab"));

    public static final Item ELECTRON = register(ID_ELECTRON, Item::new, new Item.Properties().component(DataComponents.CHARGE, -1));
    public static final Item IONISED_POWDER = register(ID_IONISED_POWDER, Item::new, new Item.Properties().component(DataComponents.CHARGE, -1));
    public static final CreativeModeTab CREATIVE_TAB = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ELECTRON))
            .title(Component.translatable("creativeTab.physics"))
            .displayItems((_, output) -> {
                output.accept(ELECTRON);
                output.accept(IONISED_POWDER);

                output.accept(Blocks.LAB_WALL);
                output.accept(Blocks.IONISER);
            })
            .build();

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ID_CREATIVE_TAB, CREATIVE_TAB);
    }
}
