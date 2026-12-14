package com.civilizationfrontier.bcn.lp;

import com.civilizationfrontier.bcn.item.BcnItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * task-227: セキュリティステーション (Logistic Security Station) 簡易版.
 * 設置ごとに固有 ID を持ち、周波数カード (item_card) を右クリで
 * ステーション ID 刻印のセキュリティカードとして発行する.
 * 素手右クリで Authorize/Deauthorize を切り替える.
 */
public class LpSecurityStationBlock extends Block implements EntityBlock {

	public LpSecurityStationBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LpSecurityStationBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (lvl, pos, st, be) -> ((LpSecurityStationBlockEntity) be).tick(lvl, pos);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide()
				|| !(level.getBlockEntity(pos) instanceof LpSecurityStationBlockEntity be)) {
			return InteractionResult.SUCCESS;
		}
		if (stack.is(BcnItems.ITEM_CARD)) {
			CustomData.update(DataComponents.CUSTOM_DATA, stack,
					tag -> tag.putInt("sec", be.stationId()));
			player.sendOverlayMessage(
					Component.literal("security card issued: station #" + be.stationId()));
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
			Player player, BlockHitResult hit) {
		if (!level.isClientSide()
				&& level.getBlockEntity(pos) instanceof LpSecurityStationBlockEntity be) {
			be.toggleAuthorized();
			player.sendOverlayMessage(Component.literal("station #" + be.stationId()
					+ (be.authorized() ? ": authorized" : ": deauthorized")));
		}
		return InteractionResult.SUCCESS;
	}
}
