package com.moltenwolfcub.physics.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.moltenwolfcub.physics.Recipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class IoniserRecipe implements Recipe<SingleRecipeInput> {
    public static final MapCodec<IoniserRecipe> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, IoniserRecipe> STREAM_CODEC;
    public static final RecipeSerializer<IoniserRecipe> SERIALIZER;

    private final Ingredient input;
    private final ItemStackTemplate result;
    private final int chargeCost;
    private final int processingTime;

    public IoniserRecipe(Ingredient input, ItemStackTemplate result, int chargeCost, int processingTime) {
        this.input = input;
        this.result = result;
        this.chargeCost = chargeCost;
        this.processingTime = processingTime;
    }

    public Ingredient input() {
        return this.input;
    }
    public ItemStackTemplate result() {
        return this.result;
    }
    public int chargeCost() {
        return this.chargeCost;
    }
    public int processingTime() {
        return this.processingTime;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.input.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return this.result.create();
    }

    @Override
    public RecipeSerializer<IoniserRecipe> getSerializer() {
        return Recipes.IONISING_SERIALIZER;
    }

    @Override
    public RecipeType<IoniserRecipe> getType() {
        return Recipes.IONISING;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.STONECUTTER; //Dummy to avoid NullPointerExceptions
    }

    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("ingredient").forGetter(IoniserRecipe::input),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(IoniserRecipe::result),
                Codec.INT.fieldOf("charge_cost").forGetter(IoniserRecipe::chargeCost),
                Codec.INT.fieldOf("processing_time").forGetter(IoniserRecipe::processingTime)
        ).apply(instance, IoniserRecipe::new));
        STREAM_CODEC =StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, IoniserRecipe::input,
                ItemStackTemplate.STREAM_CODEC, IoniserRecipe::result,
                ByteBufCodecs.VAR_INT, IoniserRecipe::chargeCost,
                ByteBufCodecs.VAR_INT, IoniserRecipe::processingTime,
                IoniserRecipe::new
        );
        SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }
}