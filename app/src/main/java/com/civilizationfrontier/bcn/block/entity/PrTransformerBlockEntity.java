package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import com.civilizationfrontier.bcn.energy.block.entity.MjStorageBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Blulectric 変圧器 (青電力 = MJ で代用).
 * FACING 面以外で HV パケットを受け、FACING 面から LV パケットを最大4個/tick 送出する
 * (10kV 高圧線 -> 通常線の降圧に相当).
 */
public class PrTransformerBlockEntity extends MjStorageBlockEntity {

	public PrTransformerBlockEntity(BlockPos pos, BlockState state) {
		super(BcnPrDeviceEntities.PR_TRANSFORMER, pos, state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, PrTransformerBlockEntity be) {
		if (level.isClientSide()) {
			return;
		}
		be.emit(level);
		be.updateActive(level, state);
	}

	@Override
	protected double capacity() {
		return MjPressure.HV.packetSize() * 4.0;
	}

	@Override
	protected double maxInputPacket() {
		return MjPressure.HV.packetSize();
	}

	@Override
	protected double maxOutputPacket() {
		return MjPressure.LV.packetSize();
	}

	@Override
	protected Direction outputFace(BlockState state) {
		return state.getValue(MjMachineBlock.FACING);
	}

	@Override
	protected int packetsPerTick() {
		return 4;
	}
}
