package com.civilizationfrontier.bcn.lp;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * task-227 追加の物流パイプ (加工補佐/ファイアーウォール/入口/出口/コネクタ/不定経路).
 * 動作は {@link LpExtraPipeBlockEntity} と共通の物流網処理に委譲する.
 * 周波数カード (item_card) でのペア設定は {@link BcnLpExtras#init()} の
 * UseBlockCallback フックが行う.
 */
public class LpExtraPipeBlock extends LogisticsPipeBlock {

	public LpExtraPipeBlock(LpKind kind, Properties properties) {
		super(kind, properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LpExtraPipeBlockEntity(pos, state);
	}
}
