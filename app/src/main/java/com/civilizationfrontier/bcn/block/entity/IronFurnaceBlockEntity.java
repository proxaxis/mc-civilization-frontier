package com.civilizationfrontier.bcn.block.entity;

import java.util.Map;

import com.civilizationfrontier.bcn.energy.BcnProcessingRecipes;
import com.civilizationfrontier.bcn.energy.BcnProcessingRecipes.Recipe;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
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
 * 鉄のかまど. 燃料燃焼式の精錬機 (燃料効率 1.25x).
 * slot 0-1 = 精錬入力, slot 2 = 出力, slot 3 = 燃料.
 * 精錬レシピは processing/iron_furnace.json.
 */
public class IronFurnaceBlockEntity extends BlockEntity implements WorldlyContainer {

	/** 燃料 1 個あたりの基準燃焼 tick (1.25 倍は適用時). */
	private static final Map<Item, Integer> FUEL_TICKS = Map.ofEntries(
			Map.entry(Items.COAL, 1600), Map.entry(Items.CHARCOAL, 1600),
			Map.entry(Items.COAL_BLOCK, 16000), Map.entry(Items.BLAZE_ROD, 2400),
			Map.entry(Items.BLAZE_POWDER, 800), Map.entry(Items.DRIED_KELP_BLOCK, 4000),
			Map.entry(Items.LAVA_BUCKET, 20000), Map.entry(Items.OAK_LOG, 300),
			Map.entry(Items.OAK_PLANKS, 300), Map.entry(Items.STICK, 100),
			Map.entry(Items.SCAFFOLDING, 50), Map.entry(Items.BAMBOO, 50));

	private static final double FUEL_EFFICIENCY = 1.25;

	private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
	private int burnTime;
	private int progress;
	private Recipe active;

	public IronFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.IRON_FURNACE, pos, state);
	}

	public static int fuelTicks(ItemStack stack) {
		Integer t = FUEL_TICKS.get(stack.getItem());
		return t == null ? 0 : (int) (t * FUEL_EFFICIENCY);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, IronFurnaceBlockEntity be) {
		if (level.isClientSide()) {
			return;
		}
		if (be.active == null) {
			Recipe found = BcnProcessingRecipes.find("iron_furnace", be.items);
			if (found != null && be.canOutput(found)) {
				be.active = found;
				be.progress = 0;
			}
		}
		boolean smelting = false;
		if (be.active != null && be.canOutput(be.active)) {
			if (be.burnTime <= 0) {
				ItemStack fuel = be.items.get(3);
				int ticks = fuelTicks(fuel);
				if (ticks > 0) {
					fuel.shrink(1);
					be.burnTime = ticks;
				} else {
					be.active = null;
				}
			}
			if (be.active != null && be.burnTime > 0) {
				be.progress++;
				smelting = true;
				if (be.progress >= be.active.ticks()) {
					BcnProcessingRecipes.consume(be.active, be.items);
					be.produce(be.active);
					be.active = null;
					be.progress = 0;
				}
			}
		}
		if (be.burnTime > 0) {
			be.burnTime--;
		}
		boolean lit = be.burnTime > 0;
		if (state.getValue(MjMachineBlock.ACTIVE) != lit) {
			level.setBlock(pos, state.setValue(MjMachineBlock.ACTIVE, lit), Block.UPDATE_ALL);
		}
		if (smelting) {
			be.setChanged();
		}
	}

	private boolean canOutput(Recipe recipe) {
		ItemStack out = items.get(2);
		return out.isEmpty()
				|| (out.is(recipe.output()) && out.getCount() + recipe.outCount() <= out.getMaxStackSize());
	}

	private void produce(Recipe recipe) {
		ItemStack out = items.get(2);
		if (out.isEmpty()) {
			items.set(2, new ItemStack(recipe.output(), recipe.outCount()));
		} else {
			out.grow(recipe.outCount());
		}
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
		return switch (side) {
		case DOWN -> new int[]{2};
		case UP -> new int[]{0, 1};
		default -> new int[]{3};
		};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return slot == 3 ? fuelTicks(stack) > 0 : slot < 2;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return slot == 2;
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
		output.putInt("burn_time", burnTime);
		output.putInt("progress", progress);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		burnTime = input.getIntOr("burn_time", 0);
		progress = input.getIntOr("progress", 0);
	}
}
