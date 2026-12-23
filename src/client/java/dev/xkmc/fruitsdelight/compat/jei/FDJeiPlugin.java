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

	private static ItemStack show(Block block) {
		var item = FDCauldrons.display(block);
		return item != null ? new ItemStack(item) : new ItemStack(Items.CAULDRON);
	}

	private static List<ItemStack> stacks(Ingredient ingredient, int count) {
		return ingredient.items().map(h -> new ItemStack(h.value(), count)).toList();
	}

	private static List<ItemStack> stacks(net.minecraft.world.level.ItemLike item, int count) {
		return List.of(new ItemStack(item, count));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		List<CauldronJeiRecipe> list = new ArrayList<>();
		ItemStack water = show(Blocks.WATER_CAULDRON);
		ItemStack lemonade = show(FDCauldrons.LEMONADE);
		ItemStack empty = new ItemStack(Items.CAULDRON);
		list.add(new CauldronJeiRecipe(water, stacks(FDFood.LEMON_SLICE.item, 1), false, lemonade, null));
		list.add(new CauldronJeiRecipe(lemonade, stacks(Items.GLASS_BOTTLE, 3), false, empty, new ItemStack(FDJuice.LEMON_JUICE.item, 3)));
		for (FruitType type : FruitType.values()) {
			ItemStack fruit = show(FDCauldrons.fruit(type));
			ItemStack jam = show(FDCauldrons.jam(type));
			ItemStack jello = show(FDCauldrons.jello(type));
			try {
				int step = Math.max(1, 4 / type.jamCost);
				List<ItemStack> fruits = stacks(type.getFruitTag(), 12 / step);
				if (!fruits.isEmpty()) list.add(new CauldronJeiRecipe(lemonade, fruits, true, fruit, null));
			} catch (RuntimeException ignored) {
				// quả của mod chưa cài
			}
			list.add(new CauldronJeiRecipe(water, stacks(type.getJam(), 3), false, fruit, null));
			list.add(new CauldronJeiRecipe(fruit, stacks(Items.SUGAR, 1), true, jam, null));
			list.add(new CauldronJeiRecipe(jam, stacks(Items.GLASS_BOTTLE, 3), false, empty, new ItemStack(type.getJam(), 3)));
			list.add(new CauldronJeiRecipe(jam, stacks(Items.SLIME_BALL, 1), true, jello, null));
			list.add(new CauldronJeiRecipe(jello, stacks(Items.BOWL, 3), false, empty, new ItemStack(type.getJello(), 3)));
		}
		registration.addRecipes(CauldronCategory.TYPE, list);
	}

	@Override
	public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
		// Vạc chỉ để hiện trong bảng công thức: ẩn khỏi danh sách vật phẩm của JEI.
		runtime.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
				FDCauldrons.DISPLAY.values().stream().map(ItemStack::new).toList());
	}
}
