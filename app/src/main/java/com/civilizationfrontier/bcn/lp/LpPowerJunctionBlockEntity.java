package com.civilizationfrontier.bcn.lp;

import com.civilizationfrontier.bcn.energy.MjReceiver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * LP変換機の BlockEntity.
 * MJ を受け取り LP として最大 capacity まで蓄え、
 * 隣接する物流パイプ網の各パイプ (MjReceiver) へ定期的に補充する.
 * LP は MJ と等価換算 (1 LP = 1 MJ).
 */
public class LpPowerJunctionBlockEntity extends BlockEntity implements MjReceiver {

	private static final int SEND_INTERVAL = 10;
	private static final double SEND_BUDGET = 256;

	private double lp;
	private int sendCd;

	public LpPowerJunctionBlockEntity(BlockPos pos, BlockState state) {
		super(BcnLpExtraEntities.LP_POWER_JUNCTION, pos, state);
	}

	public double capacity() {
		return ((LpPowerJunctionBlock) getBlockState().getBlock()).capacity();
	}

	public double stored() {
		return lp;
	}

	@Override
	public double receive(double packetEnergy, Direction face) {
		double accepted = Math.min(capacity() - lp, packetEnergy);
		if (accepted <= 0) {
			return 0;
		}
		lp += accepted;
		setChanged();
		return accepted;
	}

	public void tick(Level level, BlockPos pos) {
		if (--sendCd > 0 || lp <= 0) {
			return;
		}
		sendCd = SEND_INTERVAL;
		double budget = Math.min(SEND_BUDGET, lp);
		for (Direction d : Direction.values()) {
			BlockPos start = pos.relative(d);
			if (!LogisticsNetwork.isItemPipe(level, start)) {
				continue;
			}
			for (BlockPos member : LogisticsNetwork.members(level, start)) {
				if (budget <= 0) {
					break;
				}
				BlockEntity be = level.getBlockEntity(member);
				if (be instanceof MjReceiver receiver && !(be instanceof LpPowerJunctionBlockEntity)) {
					double accepted = receiver.receive(budget, d);
					if (accepted > 0) {
						lp -= accepted;
						budget -= accepted;
						setChanged();
					}
				}
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putDouble("lp", lp);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		lp = in.getDoubleOr("lp", 0);
	}
}
