package com.moltenwolfcub.physics;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class Blocks {
    public static BlockItemId createId(String name) {
        Identifier id = Physics.id(name);
        return BlockItemId.create(id, id);
    }
    public static Block register(BlockItemId id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
        Block block = blockFactory.apply(properties.setId(id.block()));
        Registry.register(BuiltInRegistries.BLOCK, id.block(), block);

        BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item()));
        Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);

        return block;
    }

    public static final BlockItemId ID_LAB_WALL = createId("lab_wall");

    public static final Block LAB_WALL = register(ID_LAB_WALL,Block::new, BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK));

    public static void initialize() {
    }
}
