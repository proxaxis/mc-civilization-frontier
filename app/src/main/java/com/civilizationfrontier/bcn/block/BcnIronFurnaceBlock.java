package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.BcnIc2MachineEntities;
import com.civilizationfrontier.bcn.block.entity.IronFurnaceBlockEntity;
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

/** 鉄のかまど. アイテム右クリックで投入 (燃料は燃料スロットへ)、素手右クリックで回収. */
public class BcnIronFurnaceBlock extends MjMachineBlock {

	public BcnIronFurnaceBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new IronFurnaceBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		return ticker(type, BcnIc2MachineEntities.IRON_FURNACE, IronFurnaceBlockEntity::tick);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof IronFurnaceBlockEntity be)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			if (IronFurnaceBlockEntity.fuelTicks(stack) > 0) {
				insert(be, 3, stack, player);
			} else {
				for (int slot = 0; slot < 2 && !stack.isEmpty(); slot++) {
					insert(be, slot, stack, player);
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static void insert(IronFurnaceBlockEntity be, int slot, ItemStack stack, Player player) {
		ItemStack cur = be.getItem(slot);
		if (cur.isEmpty()) {
			be.setItem(slot, stack.copyWithCount(1));
			stack.consume(1, player);
		} else if (ItemStack.isSameItemSameComponents(cur, stack) && cur.getCount() < cur.getMaxStackSize()) {
			cur.grow(1);
			stack.consume(1, player);
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof IronFurnaceBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			for (int slot = 0; slot < 4; slot++) {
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
