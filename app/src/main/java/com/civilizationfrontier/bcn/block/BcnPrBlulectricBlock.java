package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.PrConsumerBlockEntity;
import com.civilizationfrontier.bcn.block.entity.PrGeneratorBlockEntity;
import com.civilizationfrontier.bcn.block.entity.PrTransformerBlockEntity;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import com.civilizationfrontier.bcn.energy.block.entity.EnvGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Project:Red Blulectric 系ブロック (青電力は MJ で代用).
 * FACING = 出力面、ACTIVE = 稼働表示.
 * - BLULECTRIC_FURNACE: MJ 消費の精錬機 (vanilla 精錬レシピを 2 倍速で処理)
 * - CHARGING_BENCH: 中の充電式アイテムへ MJ を供給
 * - TRANSFORMER: HV 受け取り LV 出力の変圧器
 * - THERMOPILE: 隣接する熱源/冷源の温度差から MJ 発電
 * - KINETIC_GENERATOR: 風車/風力タービンアイテム装着で風力 MJ 発電
 */
public class BcnPrBlulectricBlock extends MjMachineBlock {

	public enum Kind {
		BLULECTRIC_FURNACE, CHARGING_BENCH, TRANSFORMER, THERMOPILE, KINETIC_GENERATOR
	}

	private final Kind kind;

	public BcnPrBlulectricBlock(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
	}

	public Kind kind() {
		return kind;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return switch (kind) {
			case BLULECTRIC_FURNACE, CHARGING_BENCH -> new PrConsumerBlockEntity(pos, state);
			case TRANSFORMER -> new PrTransformerBlockEntity(pos, state);
			case THERMOPILE, KINETIC_GENERATOR -> new PrGeneratorBlockEntity(pos, state);
		};
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		return (lvl, pos, st, be) -> {
			if (be instanceof PrConsumerBlockEntity c) {
				PrConsumerBlockEntity.tick(lvl, pos, st, c);
			} else if (be instanceof PrTransformerBlockEntity t) {
				PrTransformerBlockEntity.tick(lvl, pos, st, t);
			} else if (be instanceof PrGeneratorBlockEntity g) {
				EnvGeneratorBlockEntity.tick(lvl, pos, st, g);
			}
		};
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (kind == Kind.KINETIC_GENERATOR
				&& level.getBlockEntity(pos) instanceof PrGeneratorBlockEntity be
				&& (stack.is(BcnPrDevices.WOODEN_WINDMILL) || stack.is(BcnPrDevices.WOODEN_WIND_TURBINE))) {
			if (!level.isClientSide() && be.installBlade(stack)) {
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		}
		if ((kind == Kind.BLULECTRIC_FURNACE || kind == Kind.CHARGING_BENCH)
				&& level.getBlockEntity(pos) instanceof PrConsumerBlockEntity be && !stack.isEmpty()) {
			if (!level.isClientSide()) {
				ItemStack rest = be.insert(stack, kind == Kind.BLULECTRIC_FURNACE);
				stack.setCount(rest.getCount());
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (kind == Kind.KINETIC_GENERATOR
				&& level.getBlockEntity(pos) instanceof PrGeneratorBlockEntity be) {
			if (!level.isClientSide() && be.blade() != PrGeneratorBlockEntity.BLADE_NONE) {
				player.getInventory().add(be.takeBlade());
			}
			return InteractionResult.SUCCESS;
		}
		if ((kind == Kind.BLULECTRIC_FURNACE || kind == Kind.CHARGING_BENCH)
				&& level.getBlockEntity(pos) instanceof PrConsumerBlockEntity be) {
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
		return super.useWithoutItem(state, level, pos, player, hit);
	}
}
