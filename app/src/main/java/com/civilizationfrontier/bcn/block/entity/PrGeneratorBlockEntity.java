package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.block.BcnPrBlulectricBlock;
import com.civilizationfrontier.bcn.block.BcnPrDevices;
import com.civilizationfrontier.bcn.energy.MjPressure;
import com.civilizationfrontier.bcn.energy.block.entity.EnvGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Blulectric 環境発電機 (青電力 = MJ で代用).
 * - THERMOPILE: 隣接する熱源 (溶岩/火) と冷源 (水/氷/雪) の個数差から発電
 * - KINETIC_GENERATOR: 風車系アイテム装着時のみ風力発電 (高さ+天候依存)
 */
public class PrGeneratorBlockEntity extends EnvGeneratorBlockEntity {

	public static final int BLADE_NONE = 0;
	public static final int BLADE_WINDMILL = 1;
	public static final int BLADE_TURBINE = 2;

	private static final double WIND_MAX_RATE = 2.0;
	private static final int WIND_BASE_Y = 64;
	private static final int WIND_FULL_Y = 144;

	private int blade = BLADE_NONE;

	public PrGeneratorBlockEntity(BlockPos pos, BlockState state) {
		super(BcnPrDeviceEntities.PR_GENERATOR, pos, state);
	}

	private BcnPrBlulectricBlock.Kind kind() {
		return getBlockState().getBlock() instanceof BcnPrBlulectricBlock b
				? b.kind() : BcnPrBlulectricBlock.Kind.THERMOPILE;
	}

	public int blade() {
		return blade;
	}

	/** 風車/風力タービンアイテムを装着する. 装着済みなら false. */
	public boolean installBlade(ItemStack stack) {
		if (blade != BLADE_NONE) {
			return false;
		}
		if (stack.is(BcnPrDevices.WOODEN_WINDMILL)) {
			blade = BLADE_WINDMILL;
		} else if (stack.is(BcnPrDevices.WOODEN_WIND_TURBINE)) {
			blade = BLADE_TURBINE;
		} else {
			return false;
		}
		setChanged();
		return true;
	}

	public ItemStack takeBlade() {
		Item item = switch (blade) {
			case BLADE_WINDMILL -> BcnPrDevices.WOODEN_WINDMILL;
			case BLADE_TURBINE -> BcnPrDevices.WOODEN_WIND_TURBINE;
			default -> null;
		};
		blade = BLADE_NONE;
		setChanged();
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	@Override
	protected double computeRate(Level level, BlockPos pos, BlockState state) {
		return switch (kind()) {
			case KINETIC_GENERATOR -> kineticRate(level, pos);
			default -> thermopileRate(level, pos);
		};
	}

	/** 風力発電. 羽根未装着なら 0. y=64 で発電開始、y=144 以上で最大、雨で増量. */
	private double kineticRate(Level level, BlockPos pos) {
		if (blade == BLADE_NONE) {
			return 0;
		}
		if (level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY()) {
			return 0;
		}
		double height = Math.max(0, Math.min(1.0,
				(double) (pos.getY() - WIND_BASE_Y) / (WIND_FULL_Y - WIND_BASE_Y)));
		double weather = level.isThundering() ? 1.5 : level.isRaining() ? 1.2 : 1.0;
		double bladeFactor = blade == BLADE_TURBINE ? 1.0 : 0.6;
		return WIND_MAX_RATE * height * weather * bladeFactor;
	}

	/** 温度差発電. 隣接する熱源と冷源の合計に比例 (最大 2 MJ/t). */
	private double thermopileRate(Level level, BlockPos pos) {
		double diff = 0;
		for (Direction d : Direction.values()) {
			BlockState n = level.getBlockState(pos.relative(d));
			if (n.is(Blocks.LAVA) || n.is(Blocks.FIRE) || n.is(Blocks.SOUL_FIRE)
					|| n.getFluidState().is(Fluids.LAVA)) {
				diff += 0.5;
			} else if (n.is(Blocks.ICE) || n.is(Blocks.PACKED_ICE) || n.is(Blocks.BLUE_ICE)
					|| n.is(Blocks.SNOW_BLOCK) || n.is(Blocks.SNOW) || n.is(Blocks.POWDER_SNOW)
					|| n.getFluidState().is(Fluids.WATER)) {
				diff += 0.5;
			}
		}
		return Math.min(2.0, diff);
	}

	@Override
	protected MjPressure outputRank() {
		return MjPressure.ULV;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide()) {
			ItemStack taken = takeBlade();
			if (!taken.isEmpty()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, taken);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("blade", blade);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		blade = in.getIntOr("blade", BLADE_NONE);
	}
}
