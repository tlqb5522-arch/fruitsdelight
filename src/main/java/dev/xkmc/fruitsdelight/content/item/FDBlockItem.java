package dev.xkmc.fruitsdelight.content.item;

import dev.xkmc.fruitsdelight.init.food.IFDFood;
import dev.xkmc.fruitsdelight.util.FDConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/** Món ăn đặt được thành khối (lọ mứt, bánh măng cụt): phải ngồi xuống + chuột phải để đặt. */
public class FDBlockItem extends BlockItem implements IFDFoodItem {

	public final IFDFood food;

	public FDBlockItem(Block block, Properties props, IFDFood food) {
		super(block, props);
		this.food = food;
	}

	@Override
	public InteractionResult place(BlockPlaceContext ctx) {
		if (ctx.getPlayer() != null && !ctx.getPlayer().isShiftKeyDown())
			return InteractionResult.PASS;
		return super.place(ctx);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> list, TooltipFlag flag) {
		list.accept(Component.translatable("fruitsdelight.tooltip.place"));
		if (FDConfig.addTooltip())
			FDFoodItem.getFoodEffects(stack, list);
	}

	@Override
	public IFDFood food() {
		return food;
	}

}
