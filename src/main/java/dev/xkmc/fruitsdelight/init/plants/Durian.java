package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.block.DurianBlock;
import dev.xkmc.fruitsdelight.content.item.DurianHelmetItem;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class Durian {

	public static DurianBlock FRUIT;
	public static DurianHelmetItem UPPER;
	public static Item LOWER;

	public static Supplier<Item> buildItem(String s) {
		FRUIT = FDReg.block(s, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD).ignitedByLava().noOcclusion(), DurianBlock::new);
		var item = FDReg.blockItem(FRUIT);
		UPPER = FDReg.item("durian_helmet", new Item.Properties().equippable(EquipmentSlot.HEAD), DurianHelmetItem::new, true);
		LOWER = FDReg.item("durian_shell", Item::new);
		FDReg.compost(UPPER, 0.3f);
		FDReg.compost(LOWER, 0.3f);
		return () -> item;
	}

	public static Item getSlice() {
		return FDFood.DURIAN_FLESH.item;
	}

}
