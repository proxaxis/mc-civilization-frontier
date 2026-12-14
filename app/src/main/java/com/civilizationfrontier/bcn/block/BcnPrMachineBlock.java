package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.PrMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Project:Red Mechanical 系機械の共用ブロック.
 * FACING = 前面 (吸入/作用面)、背面が搬出面. 内部動作は
 * {@link PrMachineBlockEntity} が kind で分岐する (GUI なしの簡易実装).
 * アイテムを持って右クリックで投入、素手右クリックで内容物を回収する.
 */
public class BcnPrMachineBlock extends Block implements EntityBlock {

	public enum Kind {
		BLOCK_BREAKER, DEPLOYER, EJECTOR, FILTER, IGNITER, ITEM_DETECTOR,
		TRANSPOSER, BUFFER, RELAY, REGULATOR, MANAGER, SORTING_MACHINE, SORTRON, RETRIEVER
	}

	public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);

	private final Kind kind;

	public BcnPrMachineBlock(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	public Kind kind() {
		return kind;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getNearestLookingDirection().getOpposite());
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PrMachineBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (lvl, pos, st, be) -> {
			if (be instanceof PrMachineBlockEntity m) {
				PrMachineBlockEntity.tick(lvl, pos, st, m);
			}
		};
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return kind == Kind.ITEM_DETECTOR;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		if (kind == Kind.ITEM_DETECTOR
				&& level.getBlockEntity(pos) instanceof PrMachineBlockEntity be
				&& be.pulse() > 0) {
			return 15;
		}
		return 0;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof PrMachineBlockEntity be)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			ItemStack rest = be.insert(stack);
			stack.setCount(rest.getCount());
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof PrMachineBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			for (int i = 0; i < be.getContainerSize(); i++) {
				ItemStack slot = be.getItem(i);
				if (!slot.isEmpty()) {
					player.getInventory().add(slot.copy());
					be.removeItemNoUpdate(i);
				}
			}
		}
		return InteractionResult.SUCCESS;
	}
}
