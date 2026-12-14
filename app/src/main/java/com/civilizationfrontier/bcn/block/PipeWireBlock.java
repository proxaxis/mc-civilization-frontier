package com.civilizationfrontier.bcn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * パイプワイヤー (赤/青/緑/黄). ゲート間の信号伝達用細線の簡易実装で、
 * 地面に十字の細線として敷設する独立ブロック. 当たり判定は薄板のみ.
 */
public class PipeWireBlock extends Block {

	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

	public PipeWireBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
