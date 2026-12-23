package dev.xkmc.fruitsdelight.content.cauldrons;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Vạc đang sôi (có lửa bên dưới): bọt vỡ khắp mặt nước, thỉnh thoảng sủi mạnh bắn tia nước,
 * hơi nước bốc lên, tiếng sôi lục bục (dùng tiếng nồi nấu của Farmer's Delight). Nhảy vào thì bị bỏng.
 */
public final class Boil {
	private static final Identifier STEAM = Identifier.fromNamespaceAndPath("farmersdelight", "steam");
	private static final SoundEvent BOIL = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("farmersdelight", "block.cooking_pot.boil"));
	private static final SoundEvent BOIL_THICK = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("farmersdelight", "block.cooking_pot.boil_soup"));

	private Boil() {
	}

	private static ParticleOptions steam() {
		var type = BuiltInRegistries.PARTICLE_TYPE.getValue(STEAM);
		return type instanceof SimpleParticleType simple ? simple : ParticleTypes.WHITE_SMOKE;
	}

	/** Hiệu ứng sôi phía client. surface: độ cao mặt nước trong khối (0–1); thick: mứt / thạch (sôi đặc, ít tia nước). */
	public static void animate(Level level, BlockPos pos, RandomSource random, double surface, boolean thick) {
		double y = pos.getY() + surface + 0.01;
		int pops = thick ? 1 + random.nextInt(2) : 2 + random.nextInt(3);
		for (int i = 0; i < pops; i++) {
			level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.7, y,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.7, 0, 0.02, 0);
		}
		// Sủi mạnh: một chùm bọt cùng chỗ, nước bắn lên.
		if (random.nextFloat() < (thick ? 0.15F : 0.3F)) {
			double bx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
			double bz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
			for (int i = 0; i < 4; i++) {
				level.addParticle(ParticleTypes.BUBBLE_POP, bx + (random.nextDouble() - 0.5) * 0.15, y, bz + (random.nextDouble() - 0.5) * 0.15,
						0, 0.04, 0);
			}
			if (!thick) {
				level.addParticle(ParticleTypes.SPLASH, bx, y + 0.05, bz, 0, 0.1, 0);
			}
		}
		// Hơi nước bốc lên từ miệng vạc.
		if (random.nextFloat() < 0.35F) {
			level.addParticle(steam(), pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6, pos.getY() + 1.0,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0, 0.03 + random.nextDouble() * 0.02, 0);
		}
		if (random.nextInt(5) == 0) {
			level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, thick ? BOIL_THICK : BOIL, SoundSource.BLOCKS,
					0.5F, random.nextFloat() * 0.2F + 0.9F, false);
		}
	}

	/** Sinh vật đứng trong vạc đang sôi (chân dưới mặt nước) thì bị bỏng. */
	public static void scald(Level level, BlockPos pos, Entity entity, double surface) {
		if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living) || living.fireImmune()) {
			return;
		}
		if (entity.getY() >= pos.getY() + surface || !CauldronLogic.heated(level, pos)) {
			return;
		}
		living.hurtServer(server, server.damageSources().hotFloor(), 2.0F);
	}
}
