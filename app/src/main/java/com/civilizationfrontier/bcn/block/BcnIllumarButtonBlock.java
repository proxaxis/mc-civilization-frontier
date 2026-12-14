package com.civilizationfrontier.bcn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * LED 照明ボタン (illumar_button / illumar_feedback_button).
 * 押すと 30tick のパルスを出力し、LIT で発光する.
 * feedback 版は自らのパルスに加えて外部信号を受けている間も発光を維持する.
 */
public class BcnIllumarButtonBlock extends FaceAttachedHorizontalDirectionalBlock {

	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	private static final int PRESS_TICKS = 30;

	private static final VoxelShape FLOOR_SHAPE = Block.box(5, 0, 5, 11, 2, 11);
	private static final VoxelShape CEILING_SHAPE = Block.box(5, 14, 5, 11, 16, 11);
	private static final VoxelShape WALL_NORTH_SHAPE = Block.box(5, 5, 0, 11, 11, 2);
	private static final VoxelShape WALL_SOUTH_SHAPE = Block.box(5, 5, 14, 11, 11, 16);
	private static final VoxelShape WALL_WEST_SHAPE = Block.box(0, 5, 5, 2, 11, 11);
	private static final VoxelShape WALL_EAST_SHAPE = Block.box(14, 5, 5, 16, 11, 11);

	private final boolean feedback;

	public BcnIllumarButtonBlock(Properties properties, boolean feedback) {
		super(properties);
		this.feedback = feedback;
		registerDefaultState(stateDefinition.any()
				.setValue(FACE, AttachFace.FLOOR)
				.setValue(FACING, Direction.NORTH)
				.setValue(POWERED, false)
				.setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACE, FACING, POWERED, LIT);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState state = super.getStateForPlacement(ctx);
		if (state == null) {
			return null;
		}
		return state.setValue(LIT, feedback && ctx.getLevel().hasNeighborSignal(ctx.getClickedPos()));
	}

	private void press(BlockState state, Level level, BlockPos pos) {
		if (level.isClientSide() || state.getValue(POWERED)) {
			return;
		}
		level.setBlock(pos, state.setValue(POWERED, true).setValue(LIT, true), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.3F, 0.6F);
		level.scheduleTick(pos, this, PRESS_TICKS);
		level.updateNeighborsAt(pos, this);
		Direction attached = switch (state.getValue(FACE)) {
			case FLOOR -> Direction.DOWN;
			case CEILING -> Direction.UP;
			case WALL -> state.getValue(FACING).getOpposite();
		};
		level.updateNeighborsAt(pos.relative(attached), this);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		press(state, level, pos);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		press(state, level, pos);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos,
			RandomSource random) {
		if (state.getValue(POWERED)) {
			boolean lit = feedback && level.hasNeighborSignal(pos);
			level.setBlock(pos, state.setValue(POWERED, false).setValue(LIT, lit), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.3F, 0.5F);
			level.updateNeighborsAt(pos, this);
		}
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
			net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
		if (!level.isClientSide() && feedback) {
			boolean lit = state.getValue(POWERED) || level.hasNeighborSignal(pos);
			if (lit != state.getValue(LIT)) {
				level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return state.getValue(POWERED) ? 15 : 0;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACE)) {
			case FLOOR -> FLOOR_SHAPE;
			case CEILING -> CEILING_SHAPE;
			case WALL -> switch (state.getValue(FACING)) {
				case NORTH -> WALL_NORTH_SHAPE;
				case SOUTH -> WALL_SOUTH_SHAPE;
				case WEST -> WALL_WEST_SHAPE;
				case EAST -> WALL_EAST_SHAPE;
				default -> FLOOR_SHAPE;
			};
		};
	}
}
