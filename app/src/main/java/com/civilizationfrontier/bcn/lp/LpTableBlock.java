package com.civilizationfrontier.bcn.lp;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * task-227 ロジ作業台系ブロック.
 * 右クリでアイテムを投入/要求し、素手右クリで内容を報告する.
 */
public class LpTableBlock extends Block implements EntityBlock {

	private final LpTableKind kind;

	public LpTableBlock(LpTableKind kind, Properties properties) {
		super(properties);
		this.kind = kind;
	}

	public LpTableKind kind() {
		return kind;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LpTableBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (lvl, pos, st, be) -> ((LpTableBlockEntity) be).tick(lvl, pos);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide()
				|| !(level.getBlockEntity(pos) instanceof LpTableBlockEntity be)) {
			return InteractionResult.SUCCESS;
		}
		if (kind == LpTableKind.REQUEST) {
			int sent = be.requestItem(stack);
			player.sendOverlayMessage(Component.literal(
					sent > 0 ? "requested " + sent + "x " + stack.getItem().toString()
							: "request failed (needs adjacent logistics pipe / provider)"));
			return InteractionResult.SUCCESS;
		}
		if (be.manualInsert(stack)) {
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
			Player player, BlockHitResult hit) {
		if (!level.isClientSide()
				&& level.getBlockEntity(pos) instanceof LpTableBlockEntity be) {
			player.sendOverlayMessage(Component.literal(be.describe()));
		}
		return InteractionResult.SUCCESS;
	}
}
