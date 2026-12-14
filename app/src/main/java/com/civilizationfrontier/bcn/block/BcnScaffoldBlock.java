package com.civilizationfrontier.bcn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 足場ブロック (簡易実装). 足場アイテムを持って足場を右クリックすると
 * 列の天辺へ積み上げ、側面クリックなら水平方向へ 1 マス張り出す.
 * 登攀は minecraft:climbable タグで対応.
 */
public class BcnScaffoldBlock extends Block {

	public BcnScaffoldBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (player.isSecondaryUseActive()
				|| !(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof BcnScaffoldBlock scaffold)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		BlockPos target = null;
		Direction face = hit.getDirection();
		if (face == Direction.UP || face == Direction.DOWN) {
			// 列の天辺へ積み上げ
			BlockPos top = pos;
			while (level.getBlockState(top.above()).getBlock() instanceof BcnScaffoldBlock) {
				top = top.above();
			}
			BlockPos above = top.above();
			if (level.getBlockState(above).canBeReplaced()) {
				target = above;
			}
		} else {
			// 側面: クリック面の隣へ水平に張り出す
			BlockPos side = pos.relative(face);
			if (level.getBlockState(side).canBeReplaced()) {
				target = side;
			}
		}
		if (target == null) {
			return InteractionResult.PASS;
		}
		level.setBlock(target, scaffold.defaultBlockState(), Block.UPDATE_ALL);
		level.levelEvent(2001, target, Block.getId(scaffold.defaultBlockState()));
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}
}
