package com.civilizationfrontier.bcn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 面貼り付きカバー (外装パネル facade / パイプ栓 pipe_plug の簡易実装).
 * ブロックの面に貼り付く薄板で、厚みはコンストラクタ引数 (px).
 */
public class BcnCoverBlock extends FaceAttachedHorizontalDirectionalBlock {

	private final int thickness;

	public BcnCoverBlock(Properties properties, int thickness) {
		super(properties);
		this.thickness = thickness;
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, net.minecraft.core.Direction.NORTH)
				.setValue(FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
	}

	@Override
	protected void createBlockStateDefinition(
			net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FACE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int t = thickness;
		return switch (state.getValue(FACE)) {
			case FLOOR -> Block.box(0, 0, 0, 16, t, 16);
			case CEILING -> Block.box(0, 16 - t, 0, 16, 16, 16);
			case WALL -> switch (state.getValue(FACING)) {
				case NORTH -> Block.box(0, 0, 0, 16, 16, t);
				case SOUTH -> Block.box(0, 0, 16 - t, 16, 16, 16);
				case WEST -> Block.box(0, 0, 0, t, 16, 16);
				case EAST -> Block.box(16 - t, 0, 0, 16, 16, 16);
				default -> Block.box(0, 0, 0, 16, t, 16);
			};
		};
	}
}
