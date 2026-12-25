package dev.xkmc.fruitsdelight.client;

import dev.xkmc.fruitsdelight.content.block.JamBlock;
import dev.xkmc.fruitsdelight.content.block.JelloBlock;
import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.plants.FDMelons;
import dev.xkmc.fruitsdelight.init.registrate.FDBlocks;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import dev.xkmc.fruitsdelight.init.registrate.FDItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;

import java.util.List;

public class FruitsDelightClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		FruitsDelight.initDiegesis("dev.xkmc.fruitsdelight.client.diegesis.CauldronStationClient");
		net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, FruitsDelight.loc("jam_layer"), JamLayerTint.MAP_CODEC);

		for (FruitType type : FruitType.values()) {
			int i = type.ordinal();
			var tint = List.of(BlockTintSources.constant(type.color));
			BlockColorRegistry.register(tint, FDBlocks.JAM[i], FDBlocks.JELLO[i], FDItems.JAM_BOTTLE[i]);
		}
		// Vạc: nước chanh vàng nhạt, nước quả đậm dần theo độ đậm, mứt / thạch màu quả.
		int lemonade = CauldronTint.mix(0xFFFFFFFF, FruitType.LEMON.color, 0.75F);
		BlockColorRegistry.register(List.of(BlockTintSources.constant(lemonade)), dev.xkmc.fruitsdelight.init.food.FDCauldrons.LEMONADE);
		for (FruitType type : FruitType.values()) {
			BlockColorRegistry.register(List.of(new CauldronTint(lemonade, type.color)), dev.xkmc.fruitsdelight.init.food.FDCauldrons.fruit(type));
			BlockColorRegistry.register(List.of(BlockTintSources.constant(type.color)),
					dev.xkmc.fruitsdelight.init.food.FDCauldrons.jam(type), dev.xkmc.fruitsdelight.init.food.FDCauldrons.jello(type));
		}
		for (var melon : FDMelons.values()) {
			BlockColorRegistry.register(List.of(BlockTintSources.stem()), melon.getStem());
			BlockColorRegistry.register(List.of(BlockTintSources.constant(0xFFE0C71C)), melon.getAttachedStem());
		}

		ItemTooltipCallback.EVENT.register((stack, ctx, flag, list) -> {
			if (stack.getItem() instanceof BlockItem bi) {
				if (bi.getBlock() instanceof JamBlock) list.add(Component.translatable("fruitsdelight.tooltip.jam_block"));
				else if (bi.getBlock() instanceof JelloBlock) list.add(Component.translatable("fruitsdelight.tooltip.jello_block"));
			}
			// Mùi khả nghi: nhìn thấy hiệu ứng trong súp khả nghi.
			if (stack.is(Items.SUSPICIOUS_STEW)) {
				var player = Minecraft.getInstance().player;
				if (player != null && player.hasEffect(FDEffects.SUSPICIOUS_SMELL)) {
					var eff = stack.get(net.minecraft.core.component.DataComponents.SUSPICIOUS_STEW_EFFECTS);
					if (eff != null) {
						for (var e : eff.effects()) {
							list.add(Component.translatable(e.effect().value().getDescriptionId())
									.withStyle(e.effect().value().getCategory().getTooltipFormatting()));
						}
					}
				}
			}
			if (stack.is(dev.xkmc.fruitsdelight.init.food.FDFood.LEMON_SLICE.item)) {
				list.add(Component.translatable("fruitsdelight.tooltip.lemonade_cauldron").withStyle(net.minecraft.ChatFormatting.GRAY));
			}
			if (stack.getItem() instanceof FDFoodItem) return;
		});
	}

}
