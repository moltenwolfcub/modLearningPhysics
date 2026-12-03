package com.moltenwolfcub.physics.client.datagen;

import com.moltenwolfcub.physics.Blocks;
import com.moltenwolfcub.physics.Items;
import com.moltenwolfcub.physics.Physics;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;

public class ModelProvider extends FabricModelProvider {
    public ModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        blockModelGenerators.createTrivialCube(Blocks.LAB_WALL);
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(Blocks.IONISER, BlockModelGenerators.plainVariant(Physics.id("block/ioniser"))));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(Items.ELECTRON, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(Items.IONISED_POWDER, ModelTemplates.FLAT_ITEM);
    }

    @Override
    public String getName() {
        return "PhysicsModelProvider";
    }
}
