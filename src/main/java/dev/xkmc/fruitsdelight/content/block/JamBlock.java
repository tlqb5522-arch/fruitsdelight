package dev.xkmc.fruitsdelight.content.block;

import dev.xkmc.fruitsdelight.init.food.IFruitType;
import net.minecraft.world.level.block.HoneyBlock;

/**
 * Khối mứt: dính và trượt như khối mật ong. Với pít-tông: kéo khối thường theo, không dính khối dính khác,
 * dính với khối thạch cùng loại quả (PistonStructureResolverMixin).
 */
public class JamBlock extends HoneyBlock {

	public final IFruitType fruit;

	public JamBlock(Properties properties, IFruitType fruit) {
		super(properties);
		this.fruit = fruit;
	}

}
