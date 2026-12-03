package com.moltenwolfcub.physics;

import com.moltenwolfcub.physics.block.IoniserBlock;
import com.moltenwolfcub.physics.block.IoniserBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class Blocks {
    private static BlockItemId createId(String name) {
        Identifier id = Physics.id(name);
        return BlockItemId.create(id, id);
    }
    private static Block register(BlockItemId id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
        Block block = blockFactory.apply(properties.setId(id.block()));
        Registry.register(BuiltInRegistries.BLOCK, id.block(), block);

        BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item()));
        Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);

        return block;
    }
    private static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory, Block... blocks) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Physics.id(name), FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
    }

    public static final BlockItemId ID_LAB_WALL = createId("lab_wall");
    public static final BlockItemId ID_IONISER = createId("ioniser");

    public static final Block LAB_WALL = register(ID_LAB_WALL, Block::new, BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK));
    public static final Block IONISER = register(ID_IONISER, IoniserBlock::new, BlockBehaviour.Properties.of().noOcclusion());

    public static final BlockEntityType<IoniserBlockEntity> IONISER_BLOCK_ENTITY = register("ioniser", IoniserBlockEntity::new, IONISER);

    public static void initialize() {
    }
}
