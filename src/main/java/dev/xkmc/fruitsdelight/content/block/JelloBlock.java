package dev.xkmc.fruitsdelight.content.block;

import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.food.IFruitType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class JelloBlock extends SlimeBlock {

	public final IFruitType fruit;

	public JelloBlock(Properties properties, IFruitType fruit) {
		super(properties);
		this.fruit = fruit;
	}




	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
	}


}
