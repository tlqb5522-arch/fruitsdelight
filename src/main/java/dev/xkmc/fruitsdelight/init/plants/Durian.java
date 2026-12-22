package dev.xkmc.fruitsdelight.init.plants;

import dev.xkmc.fruitsdelight.content.item.DurianHelmetItem;
import dev.xkmc.fruitsdelight.init.FDReg;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

/** Cây sầu riêng thuộc Thai's Delight; ở đây chỉ còn mũ vỏ sầu riêng (chế từ Vỏ sầu riêng của Thai's). */
public class Durian {

	public static final DurianHelmetItem HELMET = FDReg.item("durian_helmet",
			new Item.Properties().equippable(EquipmentSlot.HEAD).stacksTo(1), DurianHelmetItem::new, true);

	public static void register() {
	}

}
