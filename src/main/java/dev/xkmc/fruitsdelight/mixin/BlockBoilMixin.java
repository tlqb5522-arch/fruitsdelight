package dev.xkmc.fruitsdelight.mixin;

import dev.xkmc.fruitsdelight.content.cauldrons.Boil;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** (Client) Vạc nước của game đặt trên lửa cũng sủi bọt, bốc hơi, kêu lục bục. */
@Mixin(Block.class)
public class BlockBoilMixin {

	@Inject(method = "animateTick", at = @At("HEAD"))
	private void fruitsdelight$boil(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (state.is(Blocks.WATER_CAULDRON) && CauldronLogic.heated(level, pos)) {
			Boil.animate(level, pos, random, (6.0 + state.getValue(LayeredCauldronBlock.LEVEL) * 3.0) / 16.0, false);
		}
	}
}
