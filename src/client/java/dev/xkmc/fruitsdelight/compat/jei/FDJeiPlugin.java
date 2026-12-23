package dev.xkmc.fruitsdelight.compat.jei;

import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FDCauldrons;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FDJuice;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/** Bảng công thức vạc (nước chanh, nước quả, mứt, thạch) trong JEI. */
public class FDJeiPlugin implements IModPlugin {

	@Override
	public Identifier getPluginUid() {
		return FruitsDelight.loc("jei_plugin");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new CauldronCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addCraftingStation(CauldronCategory.TYPE, Items.CAULDRON);
	}

	private static Component name(Block block) {
		return Component.translatable(block.getDescriptionId());
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		List<CauldronJeiRecipe> list = new ArrayList<>();
		Component water = name(Blocks.WATER_CAULDRON);
		Component lemonade = name(FDCauldrons.LEMONADE);
		Component empty = name(Blocks.CAULDRON);
		list.add(new CauldronJeiRecipe(water, Ingredient.of(FDFood.LEMON_SLICE.item), 1, false, lemonade, null));
		list.add(new CauldronJeiRecipe(lemonade, Ingredient.of(Items.GLASS_BOTTLE), 3, false, empty, new ItemStack(FDJuice.LEMON_JUICE.item, 3)));
		for (FruitType type : FruitType.values()) {
			Component fruit = name(FDCauldrons.fruit(type));
			Component jam = name(FDCauldrons.jam(type));
			Component jello = name(FDCauldrons.jello(type));
			try {
				Ingredient fruits = type.getFruitTag();
				int step = Math.max(1, 4 / type.jamCost);
				list.add(new CauldronJeiRecipe(lemonade, fruits, 12 / step, true, fruit, null));
			} catch (RuntimeException ignored) {
				// quả của mod chưa cài
			}
			list.add(new CauldronJeiRecipe(water, Ingredient.of(type.getJam()), 3, false, fruit, null));
			list.add(new CauldronJeiRecipe(fruit, Ingredient.of(Items.SUGAR), 1, true, jam, null));
			list.add(new CauldronJeiRecipe(jam, Ingredient.of(Items.GLASS_BOTTLE), 3, false, empty, new ItemStack(type.getJam(), 3)));
			list.add(new CauldronJeiRecipe(jam, Ingredient.of(Items.SLIME_BALL), 1, true, jello, null));
			list.add(new CauldronJeiRecipe(jello, Ingredient.of(Items.BOWL), 3, false, empty, new ItemStack(type.getJello(), 3)));
		}
		registration.addRecipes(CauldronCategory.TYPE, list);
	}
}
