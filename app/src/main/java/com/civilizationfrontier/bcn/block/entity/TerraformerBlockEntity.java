package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * テラフォーマー. TFBP ブループリントを 1 枚差し込み、MJ を消費して
 * 周囲 9x9x9 のブロックを緩やかに変換する簡易実装.
 *
 * blueprint → 変換:
 * - tfbp_cultivation:   dirt/coarse_dirt/sand → grass_block
 * - tfbp_irrigation:    sand/dirt → grass_block, farmland 維持
 * - tfbp_desertification: grass_block/dirt/farmland/mud → sand
 * - tfbp_chilling:      water → ice, grass_block → dirt
 * - tfbp_flatificator:  y より上の自然ブロックを除去
 */
public class TerraformerBlockEntity extends BlockEntity implements WorldlyContainer, MjReceiver {

	public static final double CAPACITY = 256.0;
	public static final double COST_MJ = 8.0;
	public static final int INTERVAL = 40;
	public static final int RADIUS = 4;

	private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
	private double energy;
	private int cooldown;

	public TerraformerBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.TERRAFORMER, pos, state);
	}

	/** ブループリントアイテムの id path ("tfbp_cultivation" 等). 非 TFBP なら空文字. */
	public static String blueprintId(ItemStack stack) {
		if (stack.isEmpty()) {
			return "";
		}
		var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
		String path = key == null ? "" : key.getPath();
		return path.startsWith("tfbp_") ? path : "";
	}

	public static void tick(Level level, BlockPos pos, BlockState state, TerraformerBlockEntity be) {
		if (level.isClientSide() || --be.cooldown > 0) {
			return;
		}
		be.cooldown = INTERVAL;
		String bp = blueprintId(be.items.get(0));
		if (bp.isEmpty() || be.energy < COST_MJ) {
			setActive(level, pos, state, false);
			return;
		}
		boolean changed = be.applyOnce(level, pos, bp, level.getRandom());
		if (changed) {
			be.energy -= COST_MJ;
		}
		setActive(level, pos, state, changed);
		be.setChanged();
	}

	/** 範囲内のランダム 1 座標へ blueprint 効果を適用. 適用できれば true. */
	private boolean applyOnce(Level level, BlockPos pos, String bp, RandomSource random) {
		for (int tries = 0; tries < 16; tries++) {
			BlockPos t = pos.offset(random.nextInt(RADIUS * 2 + 1) - RADIUS,
					random.nextInt(5) - 2, random.nextInt(RADIUS * 2 + 1) - RADIUS);
			if (t.equals(pos) || !level.isLoaded(t)) {
				continue;
			}
			BlockState cur = level.getBlockState(t);
			BlockState next = transform(bp, cur);
			if (next != null) {
				level.setBlock(t, next, Block.UPDATE_ALL);
				return true;
			}
		}
		return false;
	}

	private static BlockState transform(String bp, BlockState cur) {
		return switch (bp) {
		case "tfbp_cultivation", "tfbp_irrigation" -> {
			if (cur.is(Blocks.DIRT) || cur.is(Blocks.COARSE_DIRT) || cur.is(Blocks.ROOTED_DIRT)
					|| cur.is(Blocks.SAND)) {
				yield Blocks.GRASS_BLOCK.defaultBlockState();
			}
			yield null;
		}
		case "tfbp_desertification" -> {
			if (cur.is(Blocks.GRASS_BLOCK) || cur.is(Blocks.DIRT) || cur.is(Blocks.FARMLAND)
					|| cur.is(Blocks.MUD) || cur.is(Blocks.PODZOL) || cur.is(Blocks.MYCELIUM)) {
				yield Blocks.SAND.defaultBlockState();
			}
			yield null;
		}
		case "tfbp_chilling" -> {
			if (cur.is(Blocks.WATER)) {
				yield Blocks.ICE.defaultBlockState();
			}
			if (cur.is(Blocks.GRASS_BLOCK) || cur.is(Blocks.PODZOL) || cur.is(Blocks.MYCELIUM)) {
				yield Blocks.DIRT.defaultBlockState();
			}
			yield null;
		}
		case "tfbp_flatificator" -> {
			if (cur.is(Blocks.GRASS_BLOCK) || cur.is(Blocks.DIRT) || cur.is(Blocks.STONE)
					|| cur.is(Blocks.SAND) || cur.is(Blocks.GRAVEL) || cur.is(Blocks.SNOW)
					|| cur.is(Blocks.SHORT_GRASS) || cur.is(Blocks.TALL_GRASS)) {
				yield Blocks.AIR.defaultBlockState();
			}
			yield null;
		}
		default -> null;
		};
	}

	private static void setActive(Level level, BlockPos pos, BlockState state, boolean active) {
		if (state.getValue(MjMachineBlock.ACTIVE) != active) {
			level.setBlock(pos, state.setValue(MjMachineBlock.ACTIVE, active), Block.UPDATE_ALL);
		}
	}

	// --- MjReceiver ---

	@Override
	public double receive(double packetEnergy, Direction face) {
		if (packetEnergy > MjPressure.MV.packetSize()) {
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

	// --- WorldlyContainer (slot 0 = blueprint) ---

	@Override
	public int getContainerSize() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		return items.get(0).isEmpty();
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
		return new int[]{0};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return slot == 0 && !blueprintId(stack).isEmpty();
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return slot == 0;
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
