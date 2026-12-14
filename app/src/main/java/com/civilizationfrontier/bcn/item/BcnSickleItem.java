package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 草刈り鎌 (PR の sickle). 作物・雑草・花などの植物ブロックを破壊した時、
 * その周囲 5x5 (同一高さ) の植物もまとめて破壊する.
 * 葉ブロックを破壊した場合は 3x3x3 の葉を一括破壊する.
 */
public class BcnSickleItem extends Item {

	public BcnSickleItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		boolean result = super.mineBlock(stack, level, state, pos, entity);
		if (level.isClientSide()) {
			return result;
		}
		if (state.getBlock() instanceof VegetationBlock) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					if (dx == 0 && dz == 0) {
						continue;
					}
					BlockPos p = pos.offset(dx, 0, dz);
					if (level.getBlockState(p).getBlock() instanceof VegetationBlock) {
						level.destroyBlock(p, true, entity);
					}
				}
			}
		} else if (state.getBlock() instanceof LeavesBlock) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) {
							continue;
						}
						BlockPos p = pos.offset(dx, dy, dz);
						if (level.getBlockState(p).getBlock() instanceof LeavesBlock) {
							level.destroyBlock(p, true, entity);
						}
					}
				}
			}
		}
		return result;
	}
}
