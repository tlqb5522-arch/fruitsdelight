package dev.xkmc.fruitsdelight.content.effects;

import dev.xkmc.fruitsdelight.util.FDConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class HealAuraEffect extends RangeSearchEffect {

	public HealAuraEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	protected ParticleOptions getParticle() {
		return ParticleTypes.HEART;
	}

	protected int getRange() {
		return FDConfig.healEffectRange; 
	}

	@Override
	protected int getParticleCount(int lv) {
		return 1;
	}

	@Override
	protected int getPeriod() {
		return 60;
	}

	@Override
	protected void searchEntities(LivingEntity entity, int amplifier) {
		super.searchEntities(entity, amplifier);
		applyEffect(entity, entity, amplifier);
	}

	@Override
	protected void applyEffect(LivingEntity le, LivingEntity target, int amplifier) {
		if (target.level() instanceof net.minecraft.server.level.ServerLevel sl)
			MobEffects.INSTANT_HEALTH.value().applyInstantaneousEffect(sl, null, le, target, amplifier, 1.0);
	}

}
