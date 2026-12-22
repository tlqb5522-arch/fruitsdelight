package dev.xkmc.fruitsdelight.mixin;

import dev.xkmc.fruitsdelight.content.effects.EffectRemovalEffect;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

	@Shadow
	protected int useItemRemaining;

	@Shadow
	public abstract ItemStack getUseItem();

	/** Hiệu ứng "miễn nhiễm" (Sảng khoái, Ngọt ngào...) chặn hiệu ứng xấu tương ứng. */
	@Inject(at = @At("HEAD"), method = "canBeAffected", cancellable = true)
	public void fruitsdelight$canBeAffected(MobEffectInstance ins, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		for (var old : self.getActiveEffects()) {
			if (old.getEffect().value() instanceof EffectRemovalEffect eff && eff.set().contains(ins.getEffect())) {
				cir.setReturnValue(false);
				return;
			}
		}
	}

	/** Viên ngậm: ăn uống nhanh hơn. */
	@Inject(at = @At("RETURN"), method = "startUsingItem")
	public void fruitsdelight$startUsingItem(InteractionHand hand, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		var ins = self.getEffect(FDEffects.LOZENGE);
		if (ins == null || useItemRemaining <= 0) return;
		var con = getUseItem().get(DataComponents.CONSUMABLE);
		if (con == null) return;
		var anim = con.animation();
		if (anim == ItemUseAnimation.EAT || anim == ItemUseAnimation.DRINK) {
			useItemRemaining = Math.max(1, useItemRemaining >> (1 + ins.getAmplifier()));
		}
	}

}
