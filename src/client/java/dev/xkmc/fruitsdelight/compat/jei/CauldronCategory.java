package dev.xkmc.fruitsdelight.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

/**
 * Bảng "Vạc": [vạc trước] + [đồ cho vào ×n] (lửa nếu cần đun) → [vạc sau] [đồ múc ra].
 * Vạc vẽ bằng hình 3D có màu nước; di chuột vào để xem tên.
 */
public class CauldronCategory implements IRecipeCategory<CauldronJeiRecipe> {
	public static final IRecipeType<CauldronJeiRecipe> TYPE = IRecipeType.create("fruitsdelight", "cauldron", CauldronJeiRecipe.class);
	private static final int WIDTH = 150;
	private static final int HEIGHT = 44;

	private final IDrawable icon;

	public CauldronCategory(IGuiHelper gui) {
		this.icon = gui.createDrawableItemLike(Items.CAULDRON);
	}

	@Override
	public IRecipeType<CauldronJeiRecipe> getRecipeType() {
		return TYPE;
	}

	@Override
	public Component getTitle() {
		return Component.translatable("fruitsdelight.jei.cauldron");
	}

	@Override
	public int getWidth() {
		return WIDTH;
	}

	@Override
	public int getHeight() {
		return HEIGHT;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, CauldronJeiRecipe recipe, IFocusGroup focuses) {
		builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 4, 8).setStandardSlotBackground().add(recipe.from());
		builder.addInputSlot(36, 8).setStandardSlotBackground().addItemStacks(recipe.inputs());
		builder.addOutputSlot(92, 8).setOutputSlotBackground().add(recipe.to());
		if (recipe.output() != null && !recipe.output().isEmpty()) {
			builder.addOutputSlot(124, 8).setOutputSlotBackground().add(recipe.output());
		}
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder extras, CauldronJeiRecipe recipe, IFocusGroup focuses) {
		extras.addText(Component.literal("+"), 10, 10).setPosition(24, 12).setColor(0xFF404040);
		extras.addRecipeArrow().setPosition(60, 8);
		if (recipe.heat()) {
			extras.addAnimatedRecipeFlame(300).setPosition(64, 26);
			extras.addText(Component.translatable("fruitsdelight.jei.cauldron.heat"), 60, 10).setPosition(80, 32).setColor(0xFF7A4A10);
		}
	}
}
