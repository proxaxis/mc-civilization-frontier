package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * MJ 消費で動く採掘系電動ツール (mining_drill, diamond_drill, chain_saw).
 * 充電中は poweredSpeed で高速に掘れ、枯渇すると素手並みになる.
 * 掘削の耐久消費の代わりにブロック毎 costMj を放電する.
 */
public class ElectricToolItem extends MjPoweredItem {

	private final float poweredSpeed;
	private final int costPerBlock;

	public ElectricToolItem(int capacity, int rate, int barColor, float poweredSpeed,
			int costPerBlock, Properties properties) {
		super(capacity, rate, barColor, properties);
		this.poweredSpeed = poweredSpeed;
		this.costPerBlock = costPerBlock;
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return hasCharge(stack, costPerBlock) ? poweredSpeed : 0.6F;
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
		return hasCharge(stack, costPerBlock);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
			LivingEntity miner) {
		if (!state.isAir()) {
			drain(stack, costPerBlock);
		}
		return true;
	}
}
