package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.BcnIc2MachineEntities;
import com.civilizationfrontier.bcn.block.entity.PersonalSafeBlockEntity;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 個人チェスト. 設置者のみ中身を開けられる (非 MJ 機械だが FACING 表示のため共通基底を利用). */
public class BcnPersonalSafeBlock extends MjMachineBlock {

	public BcnPersonalSafeBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PersonalSafeBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (placer instanceof Player player
				&& level.getBlockEntity(pos) instanceof PersonalSafeBlockEntity be) {
			be.setOwner(player.getUUID());
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof PersonalSafeBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			if (be.owner() == null) {
				be.setOwner(player.getUUID());
			}
			if (be.canOpen(player)) {
				player.openMenu(be);
			} else {
				player.sendSystemMessage(Component.literal("This safe is locked"));
			}
		}
		return InteractionResult.SUCCESS;
	}
}
