package dev.xkmc.fruitsdelight.mixin;

import dev.xkmc.fruitsdelight.content.cauldrons.Boil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nhảy vào Vạc nước đang đun (có lửa bên dưới) thì bị bỏng. */
@Mixin(LayeredCauldronBlock.class)
public class LayeredCauldronBlockMixin {

	@Inject(method = "entityInside", at = @At("HEAD"))
	private void fruitsdelight$scald(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects,
									 boolean intersects, CallbackInfo ci) {
		if (state.is(Blocks.WATER_CAULDRON)) {
			Boil.scald(level, pos, entity, (6.0 + state.getValue(LayeredCauldronBlock.LEVEL) * 3.0) / 16.0);
		}
	}
}
