package com.civilizationfrontier.bcn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Project:Red 照明ブロック (lamp / lantern / cage_lamp / fixture / fallout_light).
 * LIT = 点灯中. 通常版は隣接信号で点灯し、inverted 版は信号がない時に点灯する.
 * color は 16 色展開用の染料色で、単色版では null.
 */
public class BcnLampBlock extends Block {

	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	private final DyeColor color;
	private final boolean inverted;

	public BcnLampBlock(Properties properties, DyeColor color, boolean inverted) {
		super(properties);
		this.color = color;
		this.inverted = inverted;
		registerDefaultState(stateDefinition.any().setValue(LIT, false));
	}

	public DyeColor color() {
		return color;
	}

	public boolean inverted() {
		return inverted;
	}

	private boolean litFor(boolean signal) {
		return inverted ? !signal : signal;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(LIT, litFor(ctx.getLevel().hasNeighborSignal(ctx.getClickedPos())));
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
			net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
		if (!level.isClientSide()) {
			boolean lit = litFor(level.hasNeighborSignal(pos));
			if (lit != state.getValue(LIT)) {
				level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
			}
		}
	}
}
