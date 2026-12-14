package com.civilizationfrontier.bcn.block.entity;

import java.util.Optional;

import com.civilizationfrontier.bcn.block.BcnPrBlulectricBlock;
import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import com.civilizationfrontier.bcn.item.MjBatteryItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Blulectric 消費機 BlockEntity (青電力 = MJ で代用).
 * - BLULECTRIC_FURNACE: slot 0 入力 / slot 1 出力. vanilla 精錬レシピを
 *   4 MJ/t 消費で通常の 2 倍速 (固定 100 tick) で処理する
 * - CHARGING_BENCH: 全スロットの {@link MjBatteryItem} 系へ MJ を充電する
 */
public class PrConsumerBlockEntity extends BlockEntity implements WorldlyContainer, MjReceiver {

	private static final double CAPACITY = 512.0;
	private static final double FURNACE_MJ_PER_TICK = 4.0;
	private static final int FURNACE_TICKS = 100;

	private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
	private double energy;
	private int progress;
	private RecipeHolder<SmeltingRecipe> active;

	public PrConsumerBlockEntity(BlockPos pos, BlockState state) {
		super(BcnPrDeviceEntities.PR_BLULECTRIC, pos, state);
	}

	private BcnPrBlulectricBlock.Kind kind() {
		return getBlockState().getBlock() instanceof BcnPrBlulectricBlock b
				? b.kind() : BcnPrBlulectricBlock.Kind.BLULECTRIC_FURNACE;
	}

	public static void tick(Level level, BlockPos pos, BlockState state, PrConsumerBlockEntity be) {
		if (level.isClientSide()) {
			return;
		}
		boolean running = switch (be.kind()) {
			case CHARGING_BENCH -> be.tickBench();
			default -> be.tickFurnace(level);
		};
		if (state.getValue(MjMachineBlock.ACTIVE) != running) {
			level.setBlock(pos, state.setValue(MjMachineBlock.ACTIVE, running), Block.UPDATE_ALL);
		}
	}

	// ---- 青電力かまど ----

	private boolean tickFurnace(Level level) {
		ItemStack in = items.get(0);
		if (in.isEmpty()) {
			active = null;
			progress = 0;
			return false;
		}
		SingleRecipeInput input = new SingleRecipeInput(in);
		if (active == null || !active.value().matches(input, level)) {
			Optional<RecipeHolder<SmeltingRecipe>> found = level.getServer().getRecipeManager()
					.getRecipeFor(RecipeType.SMELTING, input, level);
			active = found.orElse(null);
			progress = 0;
		}
		if (active == null) {
			return false;
		}
		ItemStack result = active.value().assemble(input);
		ItemStack out = items.get(1);
		if (!out.isEmpty() && (!ItemStack.isSameItemSameComponents(out, result)
				|| out.getCount() + result.getCount() > out.getMaxStackSize())) {
			return false;
		}
		if (energy < FURNACE_MJ_PER_TICK) {
			return false;
		}
		energy -= FURNACE_MJ_PER_TICK;
		if (++progress >= FURNACE_TICKS) {
			progress = 0;
			in.shrink(1);
			if (out.isEmpty()) {
				items.set(1, result.copy());
			} else {
				out.grow(result.getCount());
			}
		}
		setChanged();
		return true;
	}

	// ---- チャージングベンチ ----

	private boolean tickBench() {
		boolean charged = false;
		for (ItemStack stack : items) {
			if (energy <= 0) {
				break;
			}
			if (stack.getItem() instanceof MjBatteryItem battery && battery.rechargeable()) {
				int want = Math.min(battery.rate(), (int) Math.floor(energy));
				int got = battery.insert(stack, want);
				if (got > 0) {
					energy -= got;
					charged = true;
				}
			}
		}
		if (charged) {
			setChanged();
		}
		return charged;
	}

	/** 外部投入 (furnace では入力スロット 0 のみ). */
	public ItemStack insert(ItemStack stack, boolean furnaceInput) {
		int start = furnaceInput ? 0 : 0;
		int end = furnaceInput ? 1 : items.size();
		for (int i = start; i < end && !stack.isEmpty(); i++) {
			ItemStack cur = items.get(i);
			if (ItemStack.isSameItemSameComponents(cur, stack)) {
				int move = Math.min(stack.getCount(), cur.getMaxStackSize() - cur.getCount());
				cur.grow(move);
				stack.shrink(move);
			} else if (cur.isEmpty()) {
				items.set(i, stack.copy());
				stack.setCount(0);
			}
		}
		setChanged();
		return stack;
	}

	// ---- MjReceiver ----

	@Override
	public double receive(double packetEnergy, Direction face) {
		if (packetEnergy <= 0 || packetEnergy > MjPressure.LV.packetSize()) {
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
		if (kind() == BcnPrBlulectricBlock.Kind.BLULECTRIC_FURNACE) {
			return side == Direction.DOWN ? new int[]{1} : new int[]{0};
		}
		int[] all = new int[items.size()];
		for (int i = 0; i < all.length; i++) {
			all[i] = i;
		}
		return all;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return kind() == BcnPrBlulectricBlock.Kind.CHARGING_BENCH || slot == 0;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return kind() == BcnPrBlulectricBlock.Kind.CHARGING_BENCH || slot == 1;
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
		out.putDouble("energy", energy);
		out.putInt("progress", progress);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		ContainerHelper.loadAllItems(in, items);
		energy = in.getDoubleOr("energy", 0.0);
		progress = in.getIntOr("progress", 0);
	}
}
