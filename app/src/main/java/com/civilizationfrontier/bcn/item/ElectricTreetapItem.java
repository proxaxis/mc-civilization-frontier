package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 電動ツリータップ (task-223). 原木を右クリックでゴム樹液を採取
 * (30% で {@code bcn:rubber} をドロップ). 採取 1 回あたり 50 MJ を消費.
 * 手動版 treetap は task-221 (BcnIc2Mats) が登録する.
 */
public class ElectricTreetapItem extends MjPoweredItem {

	private static final int COST_PER_USE = 50;

	public ElectricTreetapItem(int capacity, int rate, Properties properties) {
		super(capacity, rate, 0xCCAA33, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (!state.is(BlockTags.LOGS)) {
			return InteractionResult.PASS;
		}
		ItemStack stack = ctx.getItemInHand();
		if (!hasCharge(stack, COST_PER_USE)) {
			return InteractionResult.FAIL;
		}
		Player player = ctx.getPlayer();
		if (!level.isClientSide()) {
			if (player != null && level.getRandom().nextDouble() < 0.3) {
				Block.popResource(level, pos.above(), new ItemStack(BcnItems.RUBBER));
			}
			drain(stack, COST_PER_USE);
		}
		return InteractionResult.SUCCESS;
	}
}
