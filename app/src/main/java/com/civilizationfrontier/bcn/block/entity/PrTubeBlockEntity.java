package com.civilizationfrontier.bcn.block.entity;

import java.util.ArrayList;
import java.util.List;

import com.civilizationfrontier.bcn.block.BcnPipeBlock;
import com.civilizationfrontier.bcn.block.BcnPrTubeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Project:Red チューブの BlockEntity.
 * アイテム輸送は {@link ItemPipeBlockEntity} 継承、無宛先アイテムの出口選択では
 * restriction チューブ方向を他の出口より後回しにする.
 * redstone_tube_frame では隣接信号を rs フラグとして保持・中継する.
 */
public class PrTubeBlockEntity extends ItemPipeBlockEntity {

	private boolean rs;

	public PrTubeBlockEntity(BlockPos pos, BlockState state) {
		super(BcnPrDeviceEntities.PNEUMATIC_TUBE, pos, state);
	}

	public boolean redstonePowered() {
		return rs;
	}

	/** 隣接信号を再評価し、変化時は近傍へ通知してチューブ網へ連鎖伝播させる. */
	public void updateRedstone(Level level, BlockPos pos) {
		boolean now = level.hasNeighborSignal(pos);
		if (now != rs) {
			rs = now;
			setChanged();
			level.updateNeighborsAt(pos, getBlockState().getBlock());
		}
	}

	@Override
	protected Direction chooseExit(Level level, BlockPos pos, Transit t) {
		if (t.dest == Transit.NO_DEST && t.routeIdx >= t.route.length) {
			BlockState state = getBlockState();
			List<Direction> free = new ArrayList<>();
			List<Direction> restricted = new ArrayList<>();
			for (Direction d : Direction.values()) {
				if (d == t.from || state.getValue(BcnPipeBlock.property(d)) == BcnPipeBlock.Conn.NONE) {
					continue;
				}
				if (level.getBlockState(pos.relative(d)).getBlock() instanceof BcnPrTubeBlock tube
						&& tube.restriction) {
					restricted.add(d);
				} else {
					free.add(d);
				}
			}
			if (!free.isEmpty()) {
				return free.get(level.getRandom().nextInt(free.size()));
			}
			if (!restricted.isEmpty()) {
				return restricted.get(level.getRandom().nextInt(restricted.size()));
			}
		}
		return super.chooseExit(level, pos, t);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putBoolean("rs", rs);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		rs = in.getBooleanOr("rs", false);
	}
}
