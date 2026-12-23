package dev.xkmc.fruitsdelight.mixin;

import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Thu nhỏ: ngồi xuống thì người chơi nhỏ bằng lúc bò, chui được vào khe cao 1 khối. */
@Mixin(Avatar.class)
public class AvatarMixin {

	@Inject(method = "getDefaultDimensions", at = @At("HEAD"), cancellable = true)
	private void fruitsdelight$shrink(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
		if (pose == Pose.CROUCHING && ((LivingEntity) (Object) this).hasEffect(FDEffects.SHRINKING)) {
			cir.setReturnValue(EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F));
		}
	}
}
