package com.civilizationfrontier.bcn.block.entity;

import java.util.List;

import com.civilizationfrontier.bcn.block.BcnIc2Machines;
import com.civilizationfrontier.bcn.energy.BcnEfp;
import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import com.civilizationfrontier.bcn.energy.block.entity.MjStorageBlockEntity;
import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 掘削機 (Miner). MJ 消費で直下を掘削し、掘ったマスへ採掘パイプ (mining_pipe) を残す.
 * ドロップは背面 (FACING の反対側) の容器へ排出、なければ機械の上へドロップ.
 * 簡易実装: パイプアイテムの消費・OD スキャナは未対応.
 */
public class MinerBlockEntity extends MjStorageBlockEntity {

	public static final int COST_MJ = 8;
	public static final int INTERVAL = 8;
	private static final double EFP_PER_OP = 2.8e-6 * INTERVAL;
	private static final GameProfile PROFILE = new GameProfile(
			java.util.UUID.fromString("5b1e8e4a-2b8f-4c4f-9f0f-0b6f9f0f0001"), "[BCN-Miner]");

	private int cy;
	private int cooldown;

	public MinerBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.MINER, pos, state);
		cy = pos.getY() - 1;
	}

	public static void tick(Level level, BlockPos pos, BlockState state, MinerBlockEntity be) {
		if (level.isClientSide() || --be.cooldown > 0 || be.energy < COST_MJ || !(level instanceof ServerLevel server)) {
			return;
		}
		if (be.cy < level.getMinY()) {
			be.updateActive(level, state);
			return;
		}
		BlockPos target = new BlockPos(pos.getX(), be.cy, pos.getZ());
		if (!level.isLoaded(target)) {
			return;
		}
		BlockState targetState = level.getBlockState(target);
		if (targetState.getDestroySpeed(level, target) < 0) {
			// 岩盤等は掘れないのでパイプは残さずスキップ
			be.cy--;
			be.cooldown = 1;
			return;
		}
		List<ItemStack> drops = List.of();
		if (!targetState.isAir() && targetState.getFluidState().isEmpty()
				&& !targetState.is(BcnIc2Machines.MINING_PIPE)) {
			ServerPlayer actor = FakePlayer.get(server, PROFILE);
			drops = Block.getDrops(targetState, server, target, level.getBlockEntity(target), actor,
					new ItemStack(Items.DIAMOND_PICKAXE));
			level.destroyBlock(target, false);
		}
		if (level.getBlockState(target).canBeReplaced()) {
			level.setBlock(target, BcnIc2Machines.MINING_PIPE.defaultBlockState(), Block.UPDATE_ALL);
		}
		be.cy--;
		be.eject(level, pos, state, drops);
		be.energy -= COST_MJ;
		be.totalEmitted++;
		be.efpBuffer += EFP_PER_OP;
		if (be.efpBuffer >= 1.0) {
			long whole = (long) be.efpBuffer;
			be.efpBuffer -= whole;
			BcnEfp.add(level.getServer(), whole);
		}
		be.cooldown = INTERVAL;
		be.setChanged();
		be.updateActive(level, state);
	}

	/** ドロップを背面 (FACING の反対面) の容器へ排出. 収まらない分は設置面上へドロップ. */
	private void eject(Level level, BlockPos pos, BlockState state, List<ItemStack> drops) {
		Direction back = state.getValue(MjMachineBlock.FACING).getOpposite();
		Container target = HopperBlockEntity.getContainerAt(level, pos.relative(back));
		for (ItemStack drop : drops) {
			if (drop.isEmpty()) {
				continue;
			}
			if (target != null) {
				drop = HopperBlockEntity.addItem(null, target, drop, back.getOpposite());
			}
			if (!drop.isEmpty()) {
				Block.popResource(level, pos.above(), drop);
			}
		}
	}

	@Override protected double capacity() { return 128; }
	@Override protected double maxInputPacket() { return MjPressure.LV.packetSize(); }
	@Override protected double maxOutputPacket() { return 0; }
	@Override protected Direction outputFace(BlockState state) { return Direction.NORTH; }
	@Override protected int packetsPerTick() { return 0; }
	@Override protected boolean acceptsInput(Direction face) { return true; }

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("cy", cy);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		cy = in.getIntOr("cy", cy);
	}
}
