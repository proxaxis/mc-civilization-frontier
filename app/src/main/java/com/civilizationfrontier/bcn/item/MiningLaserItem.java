package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;

/**
 * 採掘レーザー (task-223). 右クリックで視線方向の直線上の
 * ブロックを最大 maxBreak 個まで貫通破壊する簡易版
 * (発光・着弾はパーティクル演出、弾エンティティは持たない).
 */
public class MiningLaserItem extends MjPoweredItem {

	private static final int COST_BASE = 300;
	private static final int COST_PER_BLOCK = 40;
	private static final double RANGE = 32.0;
	private static final int MAX_BREAK = 10;

	public MiningLaserItem(int capacity, int rate, Properties properties) {
		super(capacity, rate, 0xCC3333, properties.useCooldown(1.0F));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!hasCharge(stack, COST_BASE)) {
			return InteractionResult.FAIL;
		}
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		Vec3 eye = player.getEyePosition();
		Vec3 dir = player.getLookAngle();
		int broken = 0;
		for (double d = 1.0; d <= RANGE && broken < MAX_BREAK; d += 1.0) {
			BlockPos pos = BlockPos.containing(eye.add(dir.scale(d)));
			BlockState state = level.getBlockState(pos);
			if (state.isAir() || !state.isSolid()) {
				continue; // 空気・植物・流体は貫通
			}
			if (state.getDestroySpeed(level, pos) < 0) {
				break; // 破壊不能ブロック (岩盤等) で停止
			}
			level.destroyBlock(pos, true, player);
			broken++;
		}
		drain(stack, COST_BASE + broken * COST_PER_BLOCK);
		serverLevel.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z,
				24, dir.x * 6.0, dir.y * 6.0, dir.z * 6.0, 0.1);
		return InteractionResult.SUCCESS;
	}
}
