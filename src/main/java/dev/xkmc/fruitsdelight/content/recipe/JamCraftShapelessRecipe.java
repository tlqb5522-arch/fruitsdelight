package dev.xkmc.fruitsdelight.content.recipe;

import com.mojang.serialization.MapCodec;
import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import dev.xkmc.fruitsdelight.content.item.IFDFoodItem;
import dev.xkmc.fruitsdelight.init.data.TagGen;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.registrate.FDMiscs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Công thức không định hình như vanilla, nhưng ghi lại các lọ mứt đã dùng lên món thành phẩm. */
public class JamCraftShapelessRecipe implements CraftingRecipe {

	public static final MapCodec<JamCraftShapelessRecipe> MAP_CODEC =
			ShapelessRecipe.MAP_CODEC.xmap(JamCraftShapelessRecipe::new, e -> e.base);
	public static final StreamCodec<RegistryFriendlyByteBuf, JamCraftShapelessRecipe> STREAM_CODEC =
			ShapelessRecipe.STREAM_CODEC.map(JamCraftShapelessRecipe::new, e -> e.base);

	private final ShapelessRecipe base;

	public JamCraftShapelessRecipe(ShapelessRecipe base) {
		this.base = base;
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return base.matches(input, level);
	}

	@Override
	public ItemStack assemble(CraftingInput cont) {
		ItemStack stack = base.assemble(cont);
		List<FruitType> list = new ArrayList<>();
		for (int i = 0; i < cont.size(); i++) {
			ItemStack input = cont.getItem(i);
			if (!input.isEmpty() && input.getItem() instanceof IFDFoodItem item && input.is(TagGen.JAM)) {
				list.add(item.food().fruit());
			}
		}
		return FDFoodItem.withFruits(stack, list);
	}

	@Override
	public boolean showNotification() {
		return base.showNotification();
	}

	@Override
	public String group() {
		return base.group();
	}

	@Override
	public RecipeSerializer<JamCraftShapelessRecipe> getSerializer() {
		return FDMiscs.SHAPELESS;
	}

	@Override
	public PlacementInfo placementInfo() {
		return base.placementInfo();
	}

	@Override
	public List<RecipeDisplay> display() {
		return base.display();
	}

	@Override
	public CraftingBookCategory category() {
		return base.category();
	}

}
