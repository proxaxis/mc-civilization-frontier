package com.civilizationfrontier.bcn.lp;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * task-227: LP変換機 (Logistics Power Junction).
 * 隣接する物流パイプ網に接続し、蓄えた LP (MJ 換算) を網内の各ロジパイプへ供給する.
 * EU/RF 変換機は本クラスの容量違い別名として登録する (MJ 統一方針).
 */
public class LpPowerJunctionBlock extends Block implements EntityBlock {

	private final double capacity;

	public LpPowerJunctionBlock(double capacity, Properties properties) {
		super(properties);
		this.capacity = capacity;
	}

	public double capacity() {
		return capacity;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LpPowerJunctionBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (lvl, pos, st, be) -> ((LpPowerJunctionBlockEntity) be).tick(lvl, pos);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
			Player player, BlockHitResult hit) {
		if (!level.isClientSide()
				&& level.getBlockEntity(pos) instanceof LpPowerJunctionBlockEntity be) {
			player.sendOverlayMessage(Component.literal(
					String.format("LP: %.0f / %.0f", be.stored(), be.capacity())));
		}
		return InteractionResult.SUCCESS;
	}
}
