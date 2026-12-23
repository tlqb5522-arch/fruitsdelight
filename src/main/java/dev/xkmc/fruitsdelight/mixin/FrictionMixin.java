package dev.xkmc.fruitsdelight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Chát: đi trên khối trơn (băng, thạch...) không còn trượt — ma sát như mặt đất thường. */
@Mixin(LivingEntity.class)
public class FrictionMixin {

	@ModifyExpressionValue(method = "travelInAir", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
	private float fruitsdelight$astringent(float friction) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (friction > 0.6F && self.hasEffect(FDEffects.ASTRINGENT)) {
			return 0.6F;
		}
		return friction;
	}
}
