package dev.xkmc.fruitsdelight.init.registrate;

import dev.xkmc.fruitsdelight.content.recipe.JamCraftShapelessRecipe;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class FDMiscs {

	public static final RecipeSerializer<JamCraftShapelessRecipe> SHAPELESS = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
			FruitsDelight.loc("jam_craft_shapeless"),
			new RecipeSerializer<>(JamCraftShapelessRecipe.MAP_CODEC, JamCraftShapelessRecipe.STREAM_CODEC));

	public static void register() {
	}

}
