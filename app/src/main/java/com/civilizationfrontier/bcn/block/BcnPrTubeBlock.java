package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.PrTubeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Project:Red チューブ系ブロック (pneumatic_tube / restriction_tube /
 * tube_frame / redstone_tube_frame).
 * 輸送動作は {@link com.civilizationfrontier.bcn.block.entity.ItemPipeBlockEntity}
 * の実績あるトランジット機構を継承し、restriction は出口選択の優先度を下げる.
 * redstone=true のチューブは隣接信号を中継して発信する (信号を BE に保持し
 * 連鎖伝播する簡易実装).
 */
public class BcnPrTubeBlock extends BcnPipeBlock {

	public final boolean restriction;
	public final boolean redstone;

	public BcnPrTubeBlock(Properties properties, boolean restriction, boolean redstone) {
		super(properties, false);
		this.restriction = restriction;
		this.redstone = redstone;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PrTubeBlockEntity(pos, state);
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return redstone;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		if (redstone && level.getBlockEntity(pos) instanceof PrTubeBlockEntity be && be.redstonePowered()) {
			return 15;
		}
		return 0;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState,
			boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (redstone && !level.isClientSide()
				&& level.getBlockEntity(pos) instanceof PrTubeBlockEntity be) {
			be.updateRedstone(level, pos);
		}
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
			net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
		if (redstone && !level.isClientSide()
				&& level.getBlockEntity(pos) instanceof PrTubeBlockEntity be) {
			be.updateRedstone(level, pos);
		}
	}
}
