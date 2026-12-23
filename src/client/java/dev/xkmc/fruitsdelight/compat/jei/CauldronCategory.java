package dev.xkmc.fruitsdelight.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

/** Bảng "Vạc" trong JEI: ô đồ cho vào, mũi tên (kèm ngọn lửa nếu cần đun), ô đồ múc ra, hai dòng chữ vạc trước / vạc sau. */
public class CauldronCategory implements IRecipeCategory<CauldronJeiRecipe> {
	public static final IRecipeType<CauldronJeiRecipe> TYPE = IRecipeType.create("fruitsdelight", "cauldron", CauldronJeiRecipe.class);
	private static final int WIDTH = 160;
	private static final int HEIGHT = 50;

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
		builder.addInputSlot(30, 16).setStandardSlotBackground().add(recipe.input());
		if (recipe.output() != null && !recipe.output().isEmpty()) {
			builder.addOutputSlot(112, 16).setOutputSlotBackground().add(recipe.output());
		}
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder extras, CauldronJeiRecipe recipe, IFocusGroup focuses) {
		extras.addText(Component.translatable("fruitsdelight.jei.cauldron.from", recipe.from()), WIDTH - 4, 10).setPosition(2, 2).setColor(0xFF404040);
		if (recipe.count() > 1) {
			extras.addText(Component.literal("×" + recipe.count()), 22, 10).setPosition(8, 21).setColor(0xFF404040);
		}
		if (recipe.heat()) {
			extras.addAnimatedRecipeFlame(300).setPosition(52, 18);
		}
		extras.addRecipeArrow().setPosition(74, 16);
		extras.addText(Component.translatable("fruitsdelight.jei.cauldron.to", recipe.to()), WIDTH - 4, 10).setPosition(2, 38).setColor(0xFF404040);
	}
}
