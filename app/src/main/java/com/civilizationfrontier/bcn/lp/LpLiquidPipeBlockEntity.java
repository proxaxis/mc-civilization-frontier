package com.civilizationfrontier.bcn.lp;

import java.util.List;

import com.civilizationfrontier.bcn.block.BcnPipeBlock;
import com.civilizationfrontier.bcn.block.entity.FluidPipeBlockEntity;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * task-227 液体系物流パイプの BlockEntity.
 * {@link LiquidSupplierPipeBlockEntity} の実績コードを役割別に一般化したもの.
 *
 * <p>{@code liquid} (流体 ID) / {@code amount} (維持量 droplets) は NBT 設定.
 * BASIC/REQUEST が隣接タンクへ指定液体を網内タンクから配送する (MJ 消費).
 * CONNECTOR/EXTRACTOR/INSERTION/PROVIDER/SATELLITE は搬送・挿入・抽出の
 * ベース挙動のみ (PROVIDER は要求側の探索目印としても使われる).
 */
public class LpLiquidPipeBlockEntity extends FluidPipeBlockEntity implements MjReceiver {

	public static final double POWER_CAPACITY = 128;
	public static final double COST_PER_SEND = 4;
	private static final int PULL_INTERVAL = 40;
	private static final long SEND_MAX = FluidConstants.BUCKET * 4;

	private Fluid liquid;
	private long amount;
	private double power;
	private int pullCd;

	public LpLiquidPipeBlockEntity(BlockPos pos, BlockState state) {
		super(BcnLpExtraEntities.LP_LIQUID_PIPE, pos, state);
	}

	public LpLiquidKind role() {
		return ((LpLiquidPipeBlock) getBlockState().getBlock()).kind();
	}

	public Fluid liquid() {
		return liquid;
	}

	public long amount() {
		return amount;
	}

	public double power() {
		return power;
	}

	public void setLiquid(Fluid fluid) {
		liquid = fluid;
		setChanged();
	}

	public void setAmount(long value) {
		amount = value;
		setChanged();
	}

	@Override
	public double receive(double packetEnergy, Direction face) {
		double accepted = Math.min(POWER_CAPACITY - power, packetEnergy);
		if (accepted <= 0) {
			return 0;
		}
		power += accepted;
		setChanged();
		return accepted;
	}

	@Override
	public void tick(Level level, BlockPos pos) {
		super.tick(level, pos);
		if (--pullCd > 0) {
			return;
		}
		pullCd = PULL_INTERVAL;
		if (role() != LpLiquidKind.BASIC && role() != LpLiquidKind.REQUEST) {
			return;
		}
		if (liquid == null || power < COST_PER_SEND) {
			return;
		}
		FluidVariant variant = FluidVariant.of(liquid);
		// 引き込み先: パイプ以外の隣接 FluidStorage (1 基のみ)
		BlockPos targetPos = null;
		Direction targetFace = null;
		Storage<FluidVariant> target = null;
		for (Direction d : Direction.values()) {
			BlockPos rel = pos.relative(d);
			if (level.getBlockState(rel).getBlock() instanceof BcnPipeBlock) {
				continue;
			}
			Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, rel, d.getOpposite());
			if (storage != null) {
				targetPos = rel;
				targetFace = d;
				target = storage;
				break;
			}
		}
		if (target == null) {
			return;
		}
		// BASIC は amount 未指定時 1 バケツ維持、REQUEST は amount 分を維持
		long want = amount > 0 ? amount : FluidConstants.BUCKET;
		long deficit = want - stored(target, variant) - inFlight(level, pos, variant);
		if (deficit <= 0) {
			return;
		}
		long send = Math.min(deficit, SEND_MAX);
		for (BlockPos member : LogisticsNetwork.members(level, pos, true)) {
			if (send <= 0) {
				break;
			}
			if (!(level.getBlockEntity(member) instanceof FluidPipeBlockEntity sourcePipe)) {
				continue;
			}
			for (Direction d : Direction.values()) {
				BlockPos donorPos = member.relative(d);
				if (donorPos.equals(targetPos)) {
					continue;
				}
				Storage<FluidVariant> donor = FluidStorage.SIDED.find(level, donorPos,
						d.getOpposite());
				if (donor == null || stored(donor, variant) <= 0) {
					continue;
				}
				List<Direction> route = LogisticsNetwork.route(level, member, pos, true);
				if (route == null) {
					continue;
				}
				long extracted;
				try (Transaction tx = Transaction.openOuter()) {
					extracted = donor.extract(variant, send, tx);
					if (extracted > 0) {
						tx.commit();
					}
				}
				if (extracted <= 0) {
					continue;
				}
				if (sourcePipe.addTransit(variant, extracted, d, pos.asLong(),
						targetFace.ordinal(), route)) {
					send -= extracted;
					power -= COST_PER_SEND;
					setChanged();
				} else {
					try (Transaction tx = Transaction.openOuter()) {
						donor.insert(variant, extracted, tx);
						tx.commit();
					}
				}
			}
		}
	}

	/** 宛先に向かう途中の液体量 (重複発注の抑止). */
	private long inFlight(Level level, BlockPos pos, FluidVariant variant) {
		long sum = 0;
		for (BlockPos member : LogisticsNetwork.members(level, pos, true)) {
			BlockEntity be = level.getBlockEntity(member);
			if (be instanceof FluidPipeBlockEntity pipe) {
				for (FluidTransit t : pipe.transit()) {
					if (t.dest == pos.asLong() && t.variant.equals(variant)) {
						sum += t.amount;
					}
				}
			}
		}
		return sum;
	}

	private static long stored(Storage<FluidVariant> storage, FluidVariant variant) {
		long sum = 0;
		for (StorageView<FluidVariant> view : storage) {
			if (!view.isResourceBlank() && view.getResource().equals(variant)) {
				sum += view.getAmount();
			}
		}
		return sum;
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putDouble("power", power);
		if (liquid != null) {
			out.putString("liquid", BuiltInRegistries.FLUID.getKey(liquid).toString());
		}
		out.putLong("amount", amount);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		power = in.getDoubleOr("power", 0);
		Identifier id = Identifier.tryParse(in.getStringOr("liquid", ""));
		liquid = id == null ? null : BuiltInRegistries.FLUID.getValue(id);
		amount = in.getLongOr("amount", 0);
	}
}
