package dev.xkmc.fruitsdelight.init.food;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.*;

public enum FoodType {
	JUICE(FoodClass.GLASS, 1, 0.2f, 10, false, true),
	JAM(FoodClass.JAM, 4, 0.3f, 20, false, false),
	JELLO(FoodClass.BOWL, 1, 0.3f, 20, true, true),
	FRUIT(FoodClass.NONE, 4, 0.3f, 5, false, false),
	SLICE(FoodClass.NONE, 2, 0.3f, 0, true, false),
	SHEET(FoodClass.NONE, 3, 0.3f, 10, true, false),
	STICK(FoodClass.STICK, 4, 0.4f, 10, true, false),
	SWEET(FoodClass.NONE, 8, 0.5f, 20, false, false),
	CREAM(FoodClass.GLASS, 6, 0.5f, 20, false, false),
	BOWL(FoodClass.BOWL, 8, 0.6f, 30, false, false),
	MEAL(FoodClass.BOWL, 12, 0.8f, 40, false, false),
	DESSERT(FoodClass.NONE, 5, 0.4f, 20, false, false),
	STAPLE(FoodClass.BOWL, 14, 0.8f, 40, false, false),
	ROLL(FoodClass.NONE, 3, 0.4f, 10, true, false),
	COOKIE(FoodClass.NONE, 1, 0.3f, 5, true, false),
	PLATE(FoodClass.PLATE, 9, 0.6f, 30, false, false),
	DURIAN_FLESH(FoodClass.DURIAN_FLESH, 4, 0.3f, 0, false, false),
	;

	public final int food;
	public final FoodClass cls;
	public final float sat;
	public final boolean fast, alwaysEat;
	public final int effectLevel;

	FoodType(FoodClass cls, int food, float sat, int effectLevel, boolean fast, boolean alwaysEat) {
		this.cls = cls;
		this.food = food;
		this.sat = sat;
		this.effectLevel = effectLevel;
		this.fast = fast;
		this.alwaysEat = alwaysEat;
	}

	public Item build(Item.Properties p, IFDFood type) {
		return build(p, type, null);
	}

	public Item build(Item.Properties p, IFDFood type, @Nullable Block block) {
		p.food(foodProps(food, sat), consumable(type.fruit(), type.getEffects(), null));
		return cls.build(block, p, type);
	}

	public FoodProperties foodProps(int nutrition, float saturation) {
		var val = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
		if (alwaysEat) val.alwaysEdible();
		return val.build();
	}

	/**
	 * Tạo thành phần tiêu thụ: hiệu ứng riêng của món + hiệu ứng của quả theo cấp độ món.
	 * Món phết mứt truyền thêm danh sách mứt (mỗi lọ cộng cấp JAM).
	 */
	public Consumable consumable(IFruitType main, EffectEntry[] effects, @Nullable List<? extends IFruitType> jams) {
		Consumable.Builder b = cls.drink ? Consumables.defaultDrink() : Consumables.defaultFood();
		if (fast) b.consumeSeconds(0.8f);
		if (this == JAM) b.sound(SoundEvents.HONEY_DRINK);
		Set<Holder<MobEffect>> own = new HashSet<>();
		for (var e : effects) {
			b.onConsume(new ApplyStatusEffectsConsumeEffect(e.getEffect(), e.chance()));
			own.add(e.eff());
		}
		Map<IFruitType, Integer> map = new LinkedHashMap<>();
		if (effectLevel > 0) map.put(main, effectLevel);
		if (jams != null) {
			if (!map.containsKey(main)) map.put(main, effectLevel);
			for (var t : jams) map.merge(t, JAM.effectLevel, Integer::sum);
		}
		for (var ent : map.entrySet()) {
			if (ent.getValue() <= 0) continue;
			for (var e : ent.getKey().getFruitEffects()) {
				if (jams == null && own.contains(e.eff())) continue;
				b.onConsume(new ApplyStatusEffectsConsumeEffect(e.getEffect(ent.getValue()), e.getChance(ent.getValue())));
			}
		}
		return b.build();
	}

}
