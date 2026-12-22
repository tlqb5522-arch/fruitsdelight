package dev.xkmc.fruitsdelight.content.item;

import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Mũ vỏ sầu riêng: đội lên đầu (thành phần equippable gắn khi đăng ký) tỏa hiệu ứng Xa lánh. */
public class DurianHelmetItem extends Item {

	public DurianHelmetItem(Properties prop) {
		super(prop);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (slot != EquipmentSlot.HEAD) return;
		if (entity instanceof LivingEntity le) {
			var cur = le.getEffect(FDEffects.ALIENATING);
			if (cur == null || cur.getDuration() < 20)
				le.addEffect(new MobEffectInstance(FDEffects.ALIENATING, 40, 0, true, true), le);
		}
	}

}
