package dev.xkmc.fruitsdelight.content.item;

import dev.xkmc.fruitsdelight.init.data.TagGen;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.food.IFDFood;
import dev.xkmc.fruitsdelight.init.registrate.FDItems;
import dev.xkmc.fruitsdelight.util.FDConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FDFoodItem extends Item implements IFDFoodItem {

	public static List<FruitType> getFruits(ItemStack stack) {
		return stack.getOrDefault(FDItems.FRUITS, List.of());
	}

	private static Component getTooltip(MobEffectInstance eff) {
		MutableComponent ans = Component.translatable(eff.getDescriptionId());
		if (eff.getAmplifier() > 0) {
			ans = Component.translatable("potion.withAmplifier", ans,
					Component.translatable("potion.potency." + eff.getAmplifier()));
		}
		if (eff.getDuration() > 20) {
			ans = Component.translatable("potion.withDuration", ans, MobEffectUtil.formatDuration(eff, 1, 20));
		}
		return ans.withStyle(eff.getEffect().value().getCategory().getTooltipFormatting());
	}

	/** Liệt kê hiệu ứng trong thành phần tiêu thụ (26.x không còn hiệu ứng trong FoodProperties). */
	public static void getFoodEffects(ItemStack stack, Consumer<Component> list) {
		var con = stack.get(DataComponents.CONSUMABLE);
		if (con == null) return;
		for (var ce : con.onConsumeEffects()) {
			if (!(ce instanceof ApplyStatusEffectsConsumeEffect eff)) continue;
			int chance = Math.round(eff.probability() * 100);
			for (var ins : eff.effects()) {
				Component ans = getTooltip(ins);
				list.accept(chance >= 100 ? ans : Component.translatable("fruitsdelight.tooltip.chance", ans, chance));
			}
		}
	}

	/** Ăn trực tiếp từ khối (bánh, pudding): cộng dinh dưỡng (khi div = 1) và hiệu ứng với thời gian chia div. */
	public static void eatFrom(net.minecraft.world.entity.player.Player player, ItemStack stack, int div) {
		var food = stack.get(DataComponents.FOOD);
		if (div == 1 && food != null) player.getFoodData().eat(food);
		if (player.level().isClientSide()) return;
		var con = stack.get(DataComponents.CONSUMABLE);
		if (con == null) return;
		for (var ce : con.onConsumeEffects()) {
			if (!(ce instanceof ApplyStatusEffectsConsumeEffect eff)) continue;
			if (player.getRandom().nextFloat() >= eff.probability()) continue;
			for (var ins : eff.effects()) {
				player.addEffect(new MobEffectInstance(ins.getEffect(), ins.getDuration() / div, ins.getAmplifier()));
			}
		}
	}

	public static int color(ItemStack stack, int layer) {
		var list = getFruits(stack);
		if (layer == 0 || list.isEmpty()) return -1;
		return list.get(layer % list.size()).color();
	}

	/** Gắn danh sách mứt lên món và tính lại hiệu ứng ăn. */
	public static ItemStack withFruits(ItemStack stack, List<FruitType> fruits) {
		stack.set(FDItems.FRUITS, List.copyOf(fruits));
		if (stack.getItem() instanceof IFDFoodItem fd && fd.food() != null && !fruits.isEmpty()) {
			var food = fd.food();
			var type = food.getType();
			var old = stack.get(DataComponents.FOOD);
			if (old != null) {
				stack.set(DataComponents.FOOD, type.foodProps(old.nutrition(), old.saturation() / old.nutrition() / 2));
			}
			stack.set(DataComponents.CONSUMABLE, type.consumable(food.fruit(), food.getEffects(), fruits));
		}
		return stack;
	}

	public final IFDFood food;

	public FDFoodItem(Properties props, IFDFood food) {
		super(props);
		this.food = food;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> list, TooltipFlag flag) {
		var types = getFruits(stack);
		if (!types.isEmpty()) {
			list.accept(Component.translatable("fruitsdelight.tooltip.jam_content"));
			for (var type : types) {
				list.accept(net.minecraft.network.chat.Component.translatable(type.getJam().getDescriptionId()).withStyle(ChatFormatting.GRAY));
			}
		} else if (stack.is(TagGen.ALLOW_JAM)) {
			list.accept(Component.translatable("fruitsdelight.tooltip.allow_jam"));
		}
		if (FDConfig.addTooltip())
			getFoodEffects(stack, list);
	}

	/** Thêm các biến thể đã phết mứt vào tab sáng tạo. */
	public void fillItemCategory(int size, Consumer<ItemStack> tab) {
		for (FruitType fruit : FruitType.values()) {
			List<FruitType> list = new ArrayList<>();
			for (int i = 0; i < size; i++) list.add(fruit);
			tab.accept(withFruits(new ItemStack(this), list));
		}
	}

	@Override
	public IFDFood food() {
		return food;
	}

}
