package dev.xkmc.fruitsdelight.content.effects;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Hiệu ứng vùng: tác động lên sinh vật xung quanh, vẽ vòng hạt bằng gói hạt của máy chủ. */
public abstract class RangeSearchEffect extends MobEffect {

	protected RangeSearchEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	public <T extends Entity> List<T> getEntitiesInRange(LivingEntity center, Class<T> cls) {
		Vec3 pos = center.position();
		return center.level().getEntitiesOfClass(cls, center.getBoundingBox().inflate(getRange()), e -> true)
				.stream().sorted(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).toList();
	}

	protected abstract int getRange();

	protected int getPeriod() {
		return 10;
	}

	protected boolean applicable(LivingEntity entity) {
		return true;
	}

	protected abstract ParticleOptions getParticle();

	protected int getParticleCount(int lv) {
		return 1;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity.tickCount % getPeriod() == 0) {
			searchEntities(entity, amplifier);
		}
		if (entity.tickCount % 2 == 0) {
			int r = getRange();
			Vec3 c = entity.position().add(0, entity.getEyeHeight() / 2, 0);
			for (int i = 0; i < getParticleCount(amplifier); i++) {
				float tpi = (float) (Math.PI * 2);
				Vec3 v = new Vec3(0, r, 0).xRot(tpi / 4).yRot(level.getRandom().nextFloat() * tpi);
				level.sendParticles(getParticle(), c.x + v.x, c.y + v.y, c.z + v.z, 1, 0, 0, 0, 0);
			}
		}
		return true;
	}

	protected void searchEntities(LivingEntity entity, int amplifier) {
		for (LivingEntity e : getEntitiesInRange(entity, LivingEntity.class)) {
			if (e == entity || !applicable(e)) continue;
			applyEffect(entity, e, amplifier);
		}
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tick, int amplifier) {
		return true;
	}

	protected abstract void applyEffect(LivingEntity le, LivingEntity target, int amplifier);

}
