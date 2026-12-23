package dev.xkmc.fruitsdelight.client;

import dev.xkmc.fruitsdelight.content.cauldrons.FruitCauldronBlock;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;

/** Màu nước trong vạc nước quả: từ nước chanh chuyển dần sang màu quả theo độ đậm (1–12). */
public record CauldronTint(int base, int fruit) implements BlockTintSource {

	@Override
	public int color(BlockState state) {
		float f = state.hasProperty(FruitCauldronBlock.LEVEL) ? state.getValue(FruitCauldronBlock.LEVEL) / (float) FruitCauldronBlock.MAX : 1.0F;
		return mix(base, fruit, f);
	}

	@Override
	public Set<Property<?>> relevantProperties() {
		return Set.of(FruitCauldronBlock.LEVEL);
	}

	public static int mix(int x, int y, float f) {
		int r = Math.round(((x >> 16) & 0xFF) * (1 - f) + ((y >> 16) & 0xFF) * f);
		int g = Math.round(((x >> 8) & 0xFF) * (1 - f) + ((y >> 8) & 0xFF) * f);
		int b = Math.round((x & 0xFF) * (1 - f) + (y & 0xFF) * f);
		return 0xFF000000 | r << 16 | g << 8 | b;
	}
}
