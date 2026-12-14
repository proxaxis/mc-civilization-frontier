package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 電動レンチ (task-223). {@link BcnWrenchItem} の電動版:
 * facing ブロックの回転に 50 MJ を消費する. 充電が無いと回せない.
 */
public class ElectricWrenchItem extends MjPoweredItem {

	private static final int COST_PER_USE = 50;

	public ElectricWrenchItem(int capacity, int rate, Properties properties) {
		super(capacity, rate, 0xCCAA33, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = level.getBlockState(pos);
		ItemStack stack = ctx.getItemInHand();
		for (Property<?> property : state.getProperties()) {
			if (!"facing".equals(property.getName())) {
				continue;
			}
			if (!(property instanceof EnumProperty<?> ep) || ep.getValueClass() != Direction.class) {
				continue;
			}
			if (!hasCharge(stack, COST_PER_USE)) {
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide()) {
				Direction current = (Direction) state.getValue(ep);
				Direction next = Direction.values()[(current.ordinal() + 1) % Direction.values().length];
				@SuppressWarnings({"unchecked", "rawtypes"})
				BlockState rotated = state.setValue((EnumProperty) ep, next);
				level.setBlock(pos, rotated, Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				drain(stack, COST_PER_USE);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
}
