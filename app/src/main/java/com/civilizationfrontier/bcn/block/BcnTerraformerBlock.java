package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.BcnIc2MachineEntities;
import com.civilizationfrontier.bcn.block.entity.TerraformerBlockEntity;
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

/** テラフォーマーブロック. TFBP を持って右クリックで差し込み、素手右クリックで取り出し. */
public class BcnTerraformerBlock extends MjMachineBlock {

	public BcnTerraformerBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TerraformerBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		return ticker(type, BcnIc2MachineEntities.TERRAFORMER, TerraformerBlockEntity::tick);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof TerraformerBlockEntity be)
				|| TerraformerBlockEntity.blueprintId(stack).isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && be.getItem(0).isEmpty()) {
			be.setItem(0, stack.copyWithCount(1));
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof TerraformerBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			ItemStack cur = be.getItem(0);
			if (!cur.isEmpty()) {
				player.getInventory().add(cur.copy());
				be.removeItemNoUpdate(0);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
