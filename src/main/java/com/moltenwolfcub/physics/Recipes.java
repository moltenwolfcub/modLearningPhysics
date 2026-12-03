package com.moltenwolfcub.physics;

import com.moltenwolfcub.physics.recipe.IoniserRecipe;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class Recipes {
    public static final RecipeSerializer<IoniserRecipe> IONISING_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            Physics.id("ionising"),
            IoniserRecipe.SERIALIZER
    );

    public static final RecipeType<IoniserRecipe> IONISING = Registry.register(
            BuiltInRegistries.RECIPE_TYPE,
            Physics.id("ionising"),
            new RecipeType<IoniserRecipe>() {}
    );

    public static void initialize() {
        RecipeSynchronization.synchronizeRecipeSerializer(IONISING_SERIALIZER);
    }
}
