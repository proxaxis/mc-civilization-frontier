package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/**
 * テスラコイル. レッドストーン信号が入っている間、2 秒毎に
 * 蓄積 MJ を消費して半径 4 ブロックの生物へ放電ダメージ.
 */
public class TeslaCoilBlockEntity extends BlockEntity implements MjReceiver {

	public static final double CAPACITY = 256.0;
	public static final double COST_MJ = 5.0;
	public static final int INTERVAL = 40;
	public static final float DAMAGE = 4.0f;
	public static final double RANGE = 4.0;

	private double energy;
	private int cooldown;

	public TeslaCoilBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.TESLA_COIL, pos, state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, TeslaCoilBlockEntity be) {
		if (level.isClientSide() || --be.cooldown > 0 || !(level instanceof ServerLevel server)) {
			return;
		}
		be.cooldown = INTERVAL;
		boolean fired = false;
		if (level.hasNeighborSignal(pos) && be.energy >= COST_MJ) {
			AABB box = new AABB(pos).inflate(RANGE);
			boolean hit = false;
			for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box)) {
				entity.hurtServer(server, level.damageSources().magic(), DAMAGE);
				hit = true;
			}
			if (hit) {
				be.energy -= COST_MJ;
				fired = true;
			}
		}
		if (state.getValue(MjMachineBlock.ACTIVE) != fired) {
			level.setBlock(pos, state.setValue(MjMachineBlock.ACTIVE, fired), Block.UPDATE_ALL);
		}
		be.setChanged();
	}

	// --- MjReceiver ---

	@Override
	public double receive(double packetEnergy, Direction face) {
		if (packetEnergy > MjPressure.MV.packetSize()) {
			return 0;
		}
		double accepted = Math.min(CAPACITY - energy, packetEnergy);
		if (accepted <= 0) {
			return 0;
		}
		energy += accepted;
		setChanged();
		return accepted;
	}

	// --- NBT ---

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putDouble("energy", energy);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		energy = input.getDoubleOr("energy", 0.0);
	}
}
