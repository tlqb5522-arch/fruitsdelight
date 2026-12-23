package dev.xkmc.fruitsdelight.mixin;

import dev.xkmc.fruitsdelight.content.block.JamBlock;
import dev.xkmc.fruitsdelight.content.block.JelloBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pít-tông với khối mứt / thạch:
 * - Khối mứt dính (kéo khối thường theo) nhưng không dính vào khối dính khác (Slime, Mật ong, mứt khác).
 * - Khối thạch không tự dính, chỉ dính vào Slime / Mật ong và vào khối mứt / thạch cùng loại quả.
 */
@Mixin(PistonStructureResolver.class)
public class PistonStructureResolverMixin {

	@Inject(method = "isSticky", at = @At("HEAD"), cancellable = true)
	private static void fruitsdelight$isSticky(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (state.getBlock() instanceof JamBlock) cir.setReturnValue(true);
		else if (state.getBlock() instanceof JelloBlock) cir.setReturnValue(false);
	}

	@Inject(method = "canStickToEachOther", at = @At("HEAD"), cancellable = true)
	private static void fruitsdelight$stick(BlockState a, BlockState b, CallbackInfoReturnable<Boolean> cir) {
		boolean ours = a.getBlock() instanceof JamBlock || a.getBlock() instanceof JelloBlock
				|| b.getBlock() instanceof JamBlock || b.getBlock() instanceof JelloBlock;
		if (!ours) return;
		// Thạch dính với khối mứt / thạch cùng loại quả.
		if (sameFruit(a, b) && (a.getBlock() instanceof JelloBlock || b.getBlock() instanceof JelloBlock)) {
			cir.setReturnValue(true);
			return;
		}
		if (a.getBlock() instanceof JelloBlock) {
			cir.setReturnValue(isVanillaSticky(b));
			return;
		}
		if (b.getBlock() instanceof JelloBlock) {
			cir.setReturnValue(isVanillaSticky(a));
			return;
		}
		// Còn lại có ít nhất một khối mứt: dính khối thường, không dính khối dính khác.
		BlockState other = a.getBlock() instanceof JamBlock ? b : a;
		cir.setReturnValue(!(other.getBlock() instanceof JamBlock) && !isVanillaSticky(other));
	}

	private static boolean isVanillaSticky(BlockState state) {
		return state.is(Blocks.SLIME_BLOCK) || state.is(Blocks.HONEY_BLOCK);
	}

	private static Object fruit(BlockState state) {
		if (state.getBlock() instanceof JamBlock jam) return jam.fruit;
		if (state.getBlock() instanceof JelloBlock jello) return jello.fruit;
		return null;
	}

	private static boolean sameFruit(BlockState a, BlockState b) {
		Object fa = fruit(a);
		return fa != null && fa == fruit(b);
	}
}
