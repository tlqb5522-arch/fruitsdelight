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

/**
 * Bảng "Vạc": [vạc trước] + [đồ cho vào ×n] (lửa nếu cần đun) → [vạc sau] [đồ múc ra].
 * Vạc vẽ bằng hình 3D có màu nước; di chuột vào để xem tên.
 */
public class CauldronCategory implements IRecipeCategory<CauldronJeiRecipe> {
	public static final IRecipeType<CauldronJeiRecipe> TYPE = IRecipeType.create("fruitsdelight", "cauldron", CauldronJeiRecipe.class);
	private static final int WIDTH = 136;
	private static final int HEIGHT = 58;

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

	// Bố cục giống bảng Nồi nấu: [đồ cho vào] → [VẠC LỚN, lửa bên dưới nếu cần đun] → [vạc sau] / [đồ múc ra].
	private static final int BIG_X = 50;
	private static final int BIG_Y = 6;

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, CauldronJeiRecipe recipe, IFocusGroup focuses) {
		builder.addInputSlot(4, 14).setStandardSlotBackground().addItemStacks(recipe.inputs());
		boolean hasOutput = recipe.output() != null && !recipe.output().isEmpty();
		builder.addOutputSlot(114, hasOutput ? 4 : 14).setOutputSlotBackground().add(recipe.to());
		if (hasOutput) {
			builder.addOutputSlot(114, 28).setOutputSlotBackground().add(recipe.output());
		}
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder extras, CauldronJeiRecipe recipe, IFocusGroup focuses) {
		extras.addRecipeArrow().setPosition(24, 14);
		extras.addRecipeArrow().setPosition(86, 14);
		if (recipe.heat()) {
			extras.addAnimatedRecipeFlame(300).setPosition(BIG_X + 9, BIG_Y + 34);
		}
	}

	@Override
	public void draw(CauldronJeiRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
					 net.minecraft.client.gui.GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(BIG_X, BIG_Y);
		graphics.pose().scale(2.0F, 2.0F);
		graphics.fakeItem(recipe.from(), 0, 0);
		graphics.pose().popMatrix();
	}

	@Override
	public void getTooltip(mezz.jei.api.gui.builder.ITooltipBuilder tooltip, CauldronJeiRecipe recipe,
						   mezz.jei.api.gui.ingredient.IRecipeSlotsView slots, double mouseX, double mouseY) {
		if (mouseX >= BIG_X && mouseX < BIG_X + 32 && mouseY >= BIG_Y && mouseY < BIG_Y + 32) {
			tooltip.add(recipe.from().getHoverName());
			if (recipe.heat()) {
				tooltip.add(Component.translatable("fruitsdelight.jei.cauldron.heat").withStyle(net.minecraft.ChatFormatting.GOLD));
			}
		}
	}
}
