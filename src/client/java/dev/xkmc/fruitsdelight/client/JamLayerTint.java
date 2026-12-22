package dev.xkmc.fruitsdelight.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Màu lớp mứt trên món phết mứt (thay ItemColor của bản gốc). */
public record JamLayerTint(int layer) implements ItemTintSource {

	public static final MapCodec<JamLayerTint> MAP_CODEC = Codec.INT.fieldOf("layer").xmap(JamLayerTint::new, JamLayerTint::layer);

	@Override
	public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
		return FDFoodItem.color(stack, layer);
	}

	@Override
	public MapCodec<JamLayerTint> type() {
		return MAP_CODEC;
	}

}
