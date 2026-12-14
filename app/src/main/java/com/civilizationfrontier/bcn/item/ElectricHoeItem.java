package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 電動クワ (task-223). 土系ブロックの耕起に 25 MJ を消費する簡易版.
 */
public class ElectricHoeItem extends MjPoweredItem {

	private static final int COST_PER_USE = 25;

	public ElectricHoeItem(int capacity, int rate, Properties properties) {
		super(capacity, rate, 0xCCAA33, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = level.getBlockState(pos);
		ItemStack stack = ctx.getItemInHand();
		if (!isTillable(state)) {
			return InteractionResult.PASS;
		}
		if (!hasCharge(stack, COST_PER_USE)) {
			return InteractionResult.FAIL;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
			drain(stack, COST_PER_USE);
		}
		return InteractionResult.SUCCESS;
	}

	private static boolean isTillable(BlockState state) {
		return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK)
				|| state.is(Blocks.DIRT_PATH) || state.is(Blocks.ROOTED_DIRT)
				|| state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL)
				|| state.is(Blocks.MYCELIUM);
	}
}
