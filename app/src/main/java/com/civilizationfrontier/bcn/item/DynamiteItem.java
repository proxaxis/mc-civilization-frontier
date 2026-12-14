package com.civilizationfrontier.bcn.item;

import com.civilizationfrontier.bcn.entity.BcnIc2GearEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

/**
 * ダイナマイト / 粘着ダイナマイト (task-223). 右クリックで投擲し、
 * 着弾点で小爆発. 軌道は発射時にサーバー側で即時計算し、
 * 爆発予約だけを {@link BcnIc2GearEntities} に渡す
 * (投擲エンティティを持たない設計で renderer 登録を回避).
 */
public class DynamiteItem extends Item {

	private final boolean sticky;

	public DynamiteItem(boolean sticky, Properties properties) {
		super(properties);
		this.sticky = sticky;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel serverLevel) {
			Vec3 p = player.getEyePosition();
			Vec3 v = player.getLookAngle().scale(sticky ? 0.9 : 1.3);
			v = v.add(0, 0.15, 0);
			BlockPos impact = simulate(level, p, v);
			// sticky は着弾定置で小ぶりだが確実に付くイメージ (威力は dynamite 相当)
			BcnIc2GearEntities.scheduleBlast(serverLevel, impact,
					sticky ? 1.8F : 1.5F, sticky ? 30 : 20, false, false);
			if (!player.hasInfiniteMaterials()) {
				stack.shrink(1);
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** 重力下の簡易弾道. 最初の固体ブロック衝突位置を返す. */
	private static BlockPos simulate(Level level, Vec3 p, Vec3 v) {
		Vec3 pos = p;
		Vec3 vel = v;
		for (int i = 0; i < 240; i++) {
			pos = pos.add(vel.scale(0.25));
			vel = new Vec3(vel.x * 0.99, vel.y * 0.99 - 0.04 * 0.25 * 4.0 * 0.25, vel.z * 0.99);
			BlockPos bp = BlockPos.containing(pos);
			BlockState state = level.getBlockState(bp);
			if (!state.isAir() && state.isSolid()) {
				return bp;
			}
		}
		return BlockPos.containing(pos);
	}
}
