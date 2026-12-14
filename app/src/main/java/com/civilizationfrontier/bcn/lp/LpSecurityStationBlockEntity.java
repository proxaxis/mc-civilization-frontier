package com.civilizationfrontier.bcn.lp;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * セキュリティステーションの BlockEntity.
 * 設置ごとに固有の stationId を持ち、authorize 状態を保持する (権限制御の簡易実装).
 */
public class LpSecurityStationBlockEntity extends BlockEntity {

	private int stationId;
	private boolean authorized;

	public LpSecurityStationBlockEntity(BlockPos pos, BlockState state) {
		super(BcnLpExtraEntities.LP_SECURITY_STATION, pos, state);
	}

	public int stationId() {
		return stationId;
	}

	public boolean authorized() {
		return authorized;
	}

	public void toggleAuthorized() {
		authorized = !authorized;
		setChanged();
	}

	public void tick(Level level, BlockPos pos) {
		if (stationId == 0) {
			stationId = 1 + level.getRandom().nextInt(Integer.MAX_VALUE);
			setChanged();
		}
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("sid", stationId);
		out.putBoolean("auth", authorized);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		stationId = in.getIntOr("sid", 0);
		authorized = in.getBooleanOr("auth", false);
	}
}
