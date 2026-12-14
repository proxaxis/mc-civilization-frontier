package com.civilizationfrontier.bcn.block.entity;

import java.util.List;

import com.civilizationfrontier.bcn.block.BcnPrMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Project:Red Mechanical 系機械の共用 BlockEntity (9 スロット内蔵バッファ).
 * 簡易仕様:
 * - レッドストーン立上りで 1 動作 (breaker/deployer/ejector/igniter/transposer 系)
 * - relay/regulator/manager は定期的に背面向け排出 (regulator/manager は吸入も)
 * - item_detector は通過アイテム毎に短パルスを発信
 * - filter/sorting_machine/sortron/retriever は GUI 未実装のため transposer 相当
 */
public class PrMachineBlockEntity extends BlockEntity implements WorldlyContainer {

	private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
	private boolean prevPowered;
	private int cooldown;
	private int pulse;

	public PrMachineBlockEntity(BlockPos pos, BlockState state) {
		super(BcnPrDeviceEntities.PR_MACHINE, pos, state);
	}

	public int pulse() {
		return pulse;
	}

	private BcnPrMachineBlock.Kind kind() {
		return getBlockState().getBlock() instanceof BcnPrMachineBlock b
				? b.kind() : BcnPrMachineBlock.Kind.BUFFER;
	}

	public static void tick(Level level, BlockPos pos, BlockState state, PrMachineBlockEntity be) {
		if (level.isClientSide()) {
			return;
		}
		Direction front = state.getValue(BcnPrMachineBlock.FACING);
		Direction back = front.getOpposite();
		boolean powered = level.hasNeighborSignal(pos);
		boolean rising = powered && !be.prevPowered;
		boolean falling = !powered && be.prevPowered;
		be.prevPowered = powered;
		int pulseBefore = be.pulse;

		switch (be.kind()) {
			case BLOCK_BREAKER -> {
				if (rising) {
					be.breakFront(level, pos, front);
				}
				be.flush(level, pos, back);
			}
			case DEPLOYER -> {
				if (rising) {
					be.deploy(level, pos, front);
				}
			}
			case IGNITER -> {
				if (rising) {
					be.ignite(level, pos, front);
				}
				if (falling) {
					be.extinguish(level, pos, front);
				}
			}
			case EJECTOR -> {
				if (rising) {
					be.pushOne(level, pos, back);
				}
			}
			case TRANSPOSER, FILTER, SORTING_MACHINE, SORTRON, RETRIEVER -> {
				if (rising) {
					be.pullOne(level, pos, front);
				}
				if (--be.cooldown <= 0) {
					be.cooldown = 10;
					be.suckItems(level, pos, front);
					be.pushOne(level, pos, back);
				}
			}
			case RELAY -> {
				if (--be.cooldown <= 0) {
					be.cooldown = 10;
					be.pushOne(level, pos, back);
				}
			}
			case REGULATOR, MANAGER -> {
				if (--be.cooldown <= 0) {
					be.cooldown = 10;
					be.pullOne(level, pos, front);
					be.pushOne(level, pos, back);
				}
			}
			case ITEM_DETECTOR -> {
				if (--be.cooldown <= 0) {
					be.cooldown = 4;
					if (be.pushOne(level, pos, back)) {
						be.pulse += 2;
					}
				}
				if (be.pulse > 0) {
					be.pulse--;
				}
			}
			case BUFFER -> {
			}
		}

		if ((pulseBefore == 0) != (be.pulse == 0)) {
			level.updateNeighborsAt(pos, state.getBlock());
		}
	}

	// ---- 動作プリミティブ ----

	/** 正面コンテナから 1 個取出して内部バッファへ. */
	private void pullOne(Level level, BlockPos pos, Direction front) {
		Container c = HopperBlockEntity.getContainerAt(level, pos.relative(front));
		if (c == null || c == this) {
			return;
		}
		for (int i = 0; i < c.getContainerSize(); i++) {
			ItemStack slot = c.getItem(i);
			if (!slot.isEmpty()) {
				ItemStack rest = insert(c.removeItem(i, 1));
				if (!rest.isEmpty()) {
					ejectStack(level, pos, front.getOpposite(), rest);
				}
				return;
			}
		}
	}

	/** 正面マス内のドロップ品を回収する (transposer 系の吸込み). */
	private void suckItems(Level level, BlockPos pos, Direction front) {
		BlockPos fpos = pos.relative(front);
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(fpos))) {
			ItemStack rest = insert(e.getItem().copy());
			if (rest.isEmpty()) {
				e.discard();
			} else {
				e.setItem(rest);
			}
		}
	}

	/** バッファ先頭から背面へ 1 個送出 (チューブ > コンテナ > 空中投擲). */
	private boolean pushOne(Level level, BlockPos pos, Direction back) {
		int slot = firstNonEmpty();
		if (slot < 0) {
			return false;
		}
		BlockPos out = pos.relative(back);
		ItemStack unit = items.get(slot).copyWithCount(1);
		if (level.getBlockEntity(out) instanceof ItemPipeBlockEntity pipe
				&& pipe.addTransit(unit, back.getOpposite())) {
			items.get(slot).shrink(1);
			setChanged();
			return true;
		}
		Container c = HopperBlockEntity.getContainerAt(level, out);
		if (c != null && c != this) {
			if (HopperBlockEntity.addItem(this, c, unit, back.getOpposite()).isEmpty()) {
				items.get(slot).shrink(1);
				setChanged();
				return true;
			}
			return false;
		}
		if (!level.getBlockState(out).isSolidRender()) {
			ejectStack(level, pos, back, unit);
			items.get(slot).shrink(1);
			setChanged();
			return true;
		}
		return false;
	}

	/** バッファ内アイテムを可能な限り背面へ流す. */
	private void flush(Level level, BlockPos pos, Direction back) {
		for (int i = 0; i < 8 && pushOne(level, pos, back); i++) {
		}
	}

	private void breakFront(Level level, BlockPos pos, Direction front) {
		BlockPos fpos = pos.relative(front);
		BlockState target = level.getBlockState(fpos);
		if (target.isAir() || target.getDestroySpeed(level, fpos) < 0) {
			return;
		}
		List<ItemStack> drops = Block.getDrops(target, (ServerLevel) level, fpos,
				level.getBlockEntity(fpos));
		level.destroyBlock(fpos, false);
		level.levelEvent(2001, fpos, Block.getId(target));
		for (ItemStack drop : drops) {
			ItemStack rest = insert(drop);
			if (!rest.isEmpty()) {
				ejectStack(level, pos, front.getOpposite(), rest);
			}
		}
	}

	private void deploy(Level level, BlockPos pos, Direction front) {
		int slot = firstNonEmpty();
		if (slot < 0) {
			return;
		}
		ItemStack stack = items.get(slot);
		BlockPos fpos = pos.relative(front);
		BlockState target = level.getBlockState(fpos);
		if (stack.getItem() instanceof BlockItem blockItem
				&& (target.isAir() || target.canBeReplaced())) {
			level.setBlock(fpos, blockItem.getBlock().defaultBlockState(), Block.UPDATE_ALL);
			stack.shrink(1);
			setChanged();
			return;
		}
		ejectStack(level, pos, front, stack.copyWithCount(1));
		stack.shrink(1);
		setChanged();
	}

	private void ignite(Level level, BlockPos pos, Direction front) {
		BlockPos fpos = pos.relative(front);
		BlockState target = level.getBlockState(fpos);
		if (target.isAir() || target.canBeReplaced()) {
			level.setBlock(fpos, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
	}

	private void extinguish(Level level, BlockPos pos, Direction front) {
		BlockPos fpos = pos.relative(front);
		if (level.getBlockState(fpos).getBlock() instanceof BaseFireBlock) {
			level.removeBlock(fpos, false);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
	}

	private void ejectStack(Level level, BlockPos pos, Direction to, ItemStack stack) {
		Vec3 at = Vec3.atCenterOf(pos).add(to.getStepX() * 0.8, to.getStepY() * 0.8, to.getStepZ() * 0.8);
		ItemEntity entity = new ItemEntity(level, at.x, at.y, at.z, stack);
		entity.setDeltaMovement(to.getStepX() * 0.15, to.getStepY() * 0.15, to.getStepZ() * 0.15);
		entity.setDefaultPickUpDelay();
		level.addFreshEntity(entity);
	}

	private int firstNonEmpty() {
		for (int i = 0; i < items.size(); i++) {
			if (!items.get(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	/** 内部バッファへマージ挿入. 入り切らなかった残りを返す. */
	public ItemStack insert(ItemStack stack) {
		for (ItemStack cur : items) {
			if (stack.isEmpty()) {
				break;
			}
			if (ItemStack.isSameItemSameComponents(cur, stack)) {
				int move = Math.min(stack.getCount(), cur.getMaxStackSize() - cur.getCount());
				cur.grow(move);
				stack.shrink(move);
			}
		}
		for (int i = 0; i < items.size() && !stack.isEmpty(); i++) {
			if (items.get(i).isEmpty()) {
				items.set(i, stack.copy());
				stack.setCount(0);
			}
		}
		setChanged();
		return stack;
	}

	// ---- WorldlyContainer ----

	@Override
	public int getContainerSize() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
		if (!removed.isEmpty()) {
			setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		items.set(slot, stack);
		if (stack.getCount() > getMaxStackSize()) {
			stack.setCount(getMaxStackSize());
		}
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return false;
	}

	@Override
	public void clearContent() {
		items.clear();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		int[] all = new int[items.size()];
		for (int i = 0; i < all.length; i++) {
			all[i] = i;
		}
		return all;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
		return true;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return true;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide()) {
			Containers.dropContents(level, pos, items);
		}
	}

	// ---- NBT ----

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		ContainerHelper.saveAllItems(out, items);
		out.putBoolean("prev_powered", prevPowered);
		out.putInt("pulse", pulse);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		ContainerHelper.loadAllItems(in, items);
		prevPowered = in.getBooleanOr("prev_powered", false);
		pulse = in.getIntOr("pulse", 0);
	}
}
