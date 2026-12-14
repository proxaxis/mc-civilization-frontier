package com.civilizationfrontier.bcn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * RedPower 系バスブロック (bus_converter / bus_input_panel / bus_randomizer /
 * bus_transceiver). FACING = 出力面.
 * 簡易実装: converter/input_panel/transceiver は側面入力の最大値を FACING 面に
 * そのまま再発信する. randomizer は立上り毎に出力をランダム切替する.
 */
public class BcnPrBusBlock extends Block {

	public enum Kind {
		CONVERTER, INPUT_PANEL, RANDOMIZER, TRANSCEIVER
	}

	public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty TRIGGERED = BooleanProperty.create("triggered");

	private final Kind kind;

	public BcnPrBusBlock(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(POWERED, false)
				.setValue(TRIGGERED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, POWERED, TRIGGERED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState()
				.setValue(FACING, ctx.getNearestLookingDirection().getOpposite())
				.setValue(POWERED, false).setValue(TRIGGERED, false);
	}

	/** 出力面以外の近傍 (バスブロック同士は除く) が発している信号の最大値. */
	private int inputSignal(Level level, BlockPos pos, Direction out) {
		int best = 0;
		for (Direction d : Direction.values()) {
			if (d == out) {
				continue;
			}
			BlockPos npos = pos.relative(d);
			if (level.getBlockState(npos).getBlock() instanceof BcnPrBusBlock) {
				continue;
			}
			best = Math.max(best, level.getSignal(npos, d.getOpposite()));
		}
		return best;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
			net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
		if (level.isClientSide()) {
			return;
		}
		Direction out = state.getValue(FACING);
		if (kind == Kind.RANDOMIZER) {
			boolean in = inputSignal(level, pos, out) > 0;
			boolean triggered = state.getValue(TRIGGERED);
			if (in && !triggered) {
				level.setBlock(pos, state.setValue(TRIGGERED, true)
						.setValue(POWERED, level.getRandom().nextBoolean()), Block.UPDATE_ALL);
				level.updateNeighborsAt(pos, this);
			} else if (!in && triggered) {
				level.setBlock(pos, state.setValue(TRIGGERED, false), Block.UPDATE_ALL);
				level.updateNeighborsAt(pos, this);
			}
		} else {
			// 0/非0 の閾値変化時のみ下流へ再通知 (バス連鎖での無限ループ防止)
			boolean now = inputSignal(level, pos, out) > 0;
			if (now != state.getValue(POWERED)) {
				level.setBlock(pos, state.setValue(POWERED, now), Block.UPDATE_ALL);
				level.updateNeighborsAt(pos, this);
			}
		}
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		if (direction != state.getValue(FACING)) {
			return 0;
		}
		if (kind == Kind.RANDOMIZER) {
			return state.getValue(POWERED) ? 15 : 0;
		}
		if (level instanceof Level lvl) {
			return inputSignal(lvl, pos, state.getValue(FACING));
		}
		return 0;
	}
}
