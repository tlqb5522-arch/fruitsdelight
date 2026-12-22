package dev.xkmc.fruitsdelight.init.food;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public interface IFoodFactory {

	Item build(@Nullable Block block, Item.Properties food, IFDFood type);

}
