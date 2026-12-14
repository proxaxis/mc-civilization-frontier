package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * リサイクル装置. 投入物 1 個を 20 tick + 1.2MJ で処理し、1/8 の確率で bcn:scrap を排出.
 * 棒・板ガラス・雪玉・足場はスクラップ化しない (IC2 準拠のブラックリスト).
 */
public class RecyclerBlockEntity extends BlockEntity implements WorldlyContainer, MjReceiver {

	public static final double CAPACITY = 64.0;
	public static final double COST_MJ = 1.2;
	public static final int INTERVAL = 20;
	public static final double SCRAP_CHANCE = 0.125;

	private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private double energy;
	private int cooldown;

	public RecyclerBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.RECYCLER, pos, state);
	}

	/** task-221 登録の bcn:scrap を遅延解決 (未登録なら null). */
	private static Item scrap() {
		Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse("bcn:scrap"));
		return item == Items.AIR ? null : item;
	}

	private static boolean blacklisted(ItemStack stack) {
		return stack.is(Items.STICK) || stack.is(Items.GLASS_PANE) || stack.is(Items.SNOWBALL)
				|| stack.is(com.civilizationfrontier.bcn.block.BcnIc2Machines.SCAFFOLD.asItem())
				|| stack.is(com.civilizationfrontier.bcn.block.BcnIc2Machines.IRON_SCAFFOLD.asItem());
	}

	public static void tick(Level level, BlockPos pos, BlockState state, RecyclerBlockEntity be) {
		if (level.isClientSide() || --be.cooldown > 0) {
			return;
		}
		be.cooldown = INTERVAL;
		ItemStack in = be.items.get(0);
		if (in.isEmpty() || be.energy < COST_MJ) {
			be.setActive(level, pos, state, false);
			return;
		}
		ItemStack out = be.items.get(1);
		Item scrap = scrap();
		boolean fits = out.isEmpty()
				|| (scrap != null && out.is(scrap) && out.getCount() < out.getMaxStackSize());
		if (!fits) {
			be.setActive(level, pos, state, false);
			return;
		}
		be.energy -= COST_MJ;
		in.shrink(1);
		RandomSource random = level.getRandom();
		if (!blacklisted(in) && scrap != null && random.nextDouble() < SCRAP_CHANCE) {
			if (out.isEmpty()) {
				be.items.set(1, new ItemStack(scrap));
			} else {
				out.grow(1);
			}
		}
		be.setActive(level, pos, state, true);
		be.setChanged();
	}

	private void setActive(Level level, BlockPos pos, BlockState state, boolean active) {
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
		return side == Direction.DOWN ? new int[]{1} : new int[]{0};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return slot == 0;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return slot == 1;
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
