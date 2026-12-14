package com.civilizationfrontier.bcn.item;

import com.civilizationfrontier.bcn.entity.BcnIc2GearEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/**
 * 設置型爆発物 (industrialtnt / nuke, task-223). ブロック面に
 * 右クリックで爆発物を設置した扱いにし、信管 ticks 後に爆発する
 * (設置物エンティティ/ブロックは持たない簡易版).
 * nuke フラグは放射線風の追加効果を起爆側に渡す.
 */
public class PlacedExplosiveItem extends Item {

	private final float power;
	private final int fuseTicks;
	private final boolean fire;
	private final boolean nuclear;

	public PlacedExplosiveItem(float power, int fuseTicks, boolean fire, boolean nuclear,
			Properties properties) {
		super(properties);
		this.power = power;
		this.fuseTicks = fuseTicks;
		this.fire = fire;
		this.nuclear = nuclear;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		if (level instanceof ServerLevel serverLevel) {
			BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
			BcnIc2GearEntities.scheduleBlast(serverLevel, pos, power, fuseTicks, fire, nuclear);
			if (ctx.getPlayer() != null && !ctx.getPlayer().hasInfiniteMaterials()) {
				ctx.getItemInHand().shrink(1);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
