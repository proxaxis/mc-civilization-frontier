package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.crop.CropStickBlockEntity;
import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 農薬散布機 (Crop-Matron). MJ を常時消費し、縦9x横9x高3 (±4, ±1) の園芸用支柱へ
 * 肥料/保水剤/除草剤を自動適用する簡易実装.
 * slot 0 = 肥料 (fertilizer → 栄養), slot 1 = 保水剤 (hydration_cell → 保水),
 * slot 2 = 除草剤 (weedex → 除草). 対象アイテムがあれば何でも受け付ける.
 */
public class CropMatronBlockEntity extends BlockEntity implements WorldlyContainer, MjReceiver {

	public static final double CAPACITY = 64.0;
	public static final double COST_MJ = 1.0;
	public static final int INTERVAL = 20;
	public static final int AMOUNT = 15;

	private final NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
	private double energy;
	private int cooldown;

	public CropMatronBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.CROP_MATRON, pos, state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, CropMatronBlockEntity be) {
		if (level.isClientSide() || --be.cooldown > 0) {
			return;
		}
		be.cooldown = INTERVAL;
		if (be.energy < COST_MJ) {
			setActive(level, pos, state, false);
			return;
		}
		be.energy -= COST_MJ;
		boolean worked = false;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
			if (!(level.getBlockEntity(p) instanceof CropStickBlockEntity stick)) {
				continue;
			}
			if (be.consume(0) && stick.nutrients() < CropStickBlockEntity.MAX_STORAGE) {
				stick.addNutrients(AMOUNT);
				worked = true;
			}
			if (be.consume(1) && stick.waterStored() < CropStickBlockEntity.MAX_STORAGE) {
				stick.addWater(AMOUNT);
				worked = true;
			}
			if (be.consume(2) && stick.weedExStored() < CropStickBlockEntity.MAX_STORAGE) {
				stick.addWeedEx(AMOUNT);
				worked = true;
			}
		}
		setActive(level, pos, state, worked);
		be.setChanged();
	}

	/** slot が空でなければ 1 個消費して true. */
	private boolean consume(int slot) {
		ItemStack stack = items.get(slot);
		if (stack.isEmpty()) {
			return false;
		}
		stack.shrink(1);
		return true;
	}

	private static void setActive(Level level, BlockPos pos, BlockState state, boolean active) {
		if (state.getValue(MjMachineBlock.ACTIVE) != active) {
			level.setBlock(pos, state.setValue(MjMachineBlock.ACTIVE, active), Block.UPDATE_ALL);
		}
	}

	// --- MjReceiver ---

	@Override
	public double receive(double packetEnergy, Direction face) {
		if (packetEnergy > MjPressure.LV.packetSize()) {
			return 0;
		}
		double accepted = Math.min(CAPACITY - energy, packetEnergy);
		if (accepted <= 0) {
			return 0;
		}
		energy += accepted;
		setChanged();
		return accepted;
	}

	// --- WorldlyContainer ---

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
		return true;
	}

	@Override
	public void clearContent() {
		items.clear();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return new int[]{0, 1, 2};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return true;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return true;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			Containers.dropContents(level, pos, this);
		}
	}

	// --- NBT ---

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putDouble("energy", energy);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		energy = input.getDoubleOr("energy", 0.0);
	}
}
