package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.BcnIc2MachineEntities;
import com.civilizationfrontier.bcn.block.entity.CropMatronBlockEntity;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 農薬散布機ブロック. 右クリックで肥料/セル類を 3 スロットへ補充、素手右クリックで回収. */
public class BcnCropMatronBlock extends MjMachineBlock {

	public BcnCropMatronBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CropMatronBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		return ticker(type, BcnIc2MachineEntities.CROP_MATRON, CropMatronBlockEntity::tick);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof CropMatronBlockEntity be)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			for (int slot = 0; slot < 3 && !stack.isEmpty(); slot++) {
				ItemStack cur = be.getItem(slot);
				if (cur.isEmpty()) {
					be.setItem(slot, stack.copyWithCount(1));
					stack.consume(1, player);
				} else if (ItemStack.isSameItemSameComponents(cur, stack) && cur.getCount() < cur.getMaxStackSize()) {
					cur.grow(1);
					stack.consume(1, player);
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof CropMatronBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			for (int slot = 0; slot < 3; slot++) {
				ItemStack cur = be.getItem(slot);
				if (!cur.isEmpty()) {
					player.getInventory().add(cur.copy());
					be.removeItemNoUpdate(slot);
				}
			}
		}
		return InteractionResult.SUCCESS;
	}
}
