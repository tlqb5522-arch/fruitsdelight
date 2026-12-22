package dev.xkmc.fruitsdelight.init.registrate;

import dev.xkmc.fruitsdelight.content.effects.*;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

/** Màu hiệu ứng chép thẳng từ màu quả (FruitType) để không phụ thuộc thứ tự khởi tạo lớp. */
public class FDEffects {

	public static final Holder<MobEffect> ASTRINGENT = reg("astringent", new EmptyEffect(MobEffectCategory.NEUTRAL, 0xFFE15F1E));
	public static final Holder<MobEffect> SLIDING = reg("sliding", new EmptyEffect(MobEffectCategory.NEUTRAL, 0xFFFBECD6));
	public static final Holder<MobEffect> SHRINKING = reg("shrinking", new SizeEffect(MobEffectCategory.BENEFICIAL, 0xFFCF2626));
	public static final Holder<MobEffect> LOZENGE = reg("lozenge", new EmptyEffect(MobEffectCategory.BENEFICIAL, 0xFFBECB32));
	public static final Holder<MobEffect> APPETIZING = reg("appetizing", new EmptyEffect(MobEffectCategory.BENEFICIAL, 0xFFBF1D1D));
	public static final Holder<MobEffect> RAGE_AURA = reg("rage_aura", new RageAuraEffect(MobEffectCategory.NEUTRAL, 0xFFFFB229));
	public static final Holder<MobEffect> HEAL_AURA = reg("heal_aura", new HealAuraEffect(MobEffectCategory.BENEFICIAL, 0xFFE78264));
	public static final Holder<MobEffect> REFRESHING = reg("refreshing", new EffectRemovalEffect(MobEffectCategory.BENEFICIAL, 0xFFFFE47A,
			List.of(() -> MobEffects.MINING_FATIGUE)));
	public static final Holder<MobEffect> SWEETENING = reg("sweetening", new EffectRemovalEffect(MobEffectCategory.BENEFICIAL, 0xFFFDDC28,
			List.of(() -> MobEffects.SLOWNESS)));
	public static final Holder<MobEffect> BRIGHTENING = reg("brightening", new EffectRemovalEffect(MobEffectCategory.BENEFICIAL, 0xFF5A32BF,
			List.of(() -> MobEffects.BLINDNESS, () -> MobEffects.DARKNESS)));
	public static final Holder<MobEffect> RECOVERING = reg("recovering", new EffectRemovalEffect(MobEffectCategory.BENEFICIAL, 0xFFF7970F,
			List.of(() -> MobEffects.POISON, () -> MobEffects.WITHER)));
	public static final Holder<MobEffect> CHORUS = reg("chorus", new ChorusEffect(MobEffectCategory.NEUTRAL, 0xFFD0A9D7));
	public static final Holder<MobEffect> DIGESTING = reg("digesting", new EmptyEffect(MobEffectCategory.BENEFICIAL, 0xFFE08517));
	public static final Holder<MobEffect> LEAF_PIERCING = reg("leaf_piercing", new EmptyEffect(MobEffectCategory.BENEFICIAL, 0xFF541135));
	public static final Holder<MobEffect> CYCLING = reg("cycling", new CyclingEffect(MobEffectCategory.BENEFICIAL, 0xFF89D90D));
	public static final Holder<MobEffect> DISGUSTED = reg("disgusted", new EmptyEffect(MobEffectCategory.HARMFUL, 0xFFEDD955));
	public static final Holder<MobEffect> ALIENATING = reg("alienating", new AlienatingAuraEffect(MobEffectCategory.BENEFICIAL, 0xFFEDD955));
	public static final Holder<MobEffect> SUSPICIOUS_SMELL = reg("suspicious_smell", new EmptyEffect(MobEffectCategory.BENEFICIAL, 0xFFEDD955));

	/** Thẻ gắn cho vật bắn của người có hiệu ứng Xuyên lá. */
	public static final String LEAF_PIERCING_TAG = FruitsDelight.MODID + ":leaf_piercing";

	private static Holder<MobEffect> reg(String name, MobEffect eff) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, FruitsDelight.loc(name), eff);
	}

	public static void register() {
	}

}
