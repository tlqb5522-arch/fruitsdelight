package dev.xkmc.fruitsdelight.mixin;

import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Trượt: người lái thuyền có hiệu ứng Trượt thì thuyền lướt trên mặt khối như trên băng (cấp cao trơn hơn). */
@Mixin(AbstractBoat.class)
public class AbstractBoatMixin {

	@Inject(method = "getGroundFriction", at = @At("RETURN"), cancellable = true)
	private void fruitsdelight$sliding(CallbackInfoReturnable<Float> cir) {
		float friction = cir.getReturnValue();
		if (friction <= 0) return; // không chạm đất
		LivingEntity driver = ((AbstractBoat) (Object) this).getControllingPassenger();
		if (driver == null) return;
		var effect = driver.getEffect(FDEffects.SLIDING);
		if (effect == null) return;
		float slide = Math.min(0.989F, 0.95F + 0.015F * effect.getAmplifier());
		if (slide > friction) cir.setReturnValue(slide);
	}
}
