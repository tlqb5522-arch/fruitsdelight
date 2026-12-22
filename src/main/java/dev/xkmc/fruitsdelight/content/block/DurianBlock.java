package dev.xkmc.fruitsdelight.content.block;

import com.mojang.serialization.MapCodec;
import dev.xkmc.fruitsdelight.init.plants.Durian;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class DurianBlock extends FallingBlock {

	public static final VoxelShape SHAPE = Shapes.or(
			box(3, 0, 3, 13, 13, 13),
			box(7, 13, 7, 9, 16, 9)
	);

	public DurianBlock(Properties pProperties) {
		super(pProperties);
	}

	protected void falling(FallingBlockEntity be) {
		be.setHurtsEntities(2, 40);
	}

	@Override
	public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
		return 0xFFEDD955;
	}

	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		return SHAPE;
	}

}
