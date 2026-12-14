package com.civilizationfrontier.bcn.item;

import com.civilizationfrontier.bcn.entity.BcnIc2GearEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerLevel;

/**
 * 遠隔起爆装置 (dynamite-o-mote, task-223). 右クリックで
 * 視線先 (最大 64 ブロック) のブロックに起爆信号を送り、
 * 中威力の爆発を 10 tick 後に発生させる簡易版.
 */
public class RemoteDetonatorItem extends Item {

	private static final double RANGE = 64.0;
	private static final float POWER = 2.5F;

	public RemoteDetonatorItem(Properties properties) {
		super(properties.stacksTo(1).useCooldown(1.0F));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel serverLevel) {
			HitResult hit = player.pick(RANGE, 1.0F, false);
			BlockPos target = hit instanceof BlockHitResult bhr
					? bhr.getBlockPos() : BlockPos.containing(hit.getLocation());
			BcnIc2GearEntities.scheduleBlast(serverLevel, target, POWER, 10, false, false);
		}
		return InteractionResult.SUCCESS;
	}
}
