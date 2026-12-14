package com.civilizationfrontier.bcn.lp;

import com.civilizationfrontier.bcn.block.BcnPipeBlock;
import com.civilizationfrontier.bcn.item.BcnWrenchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/**
 * task-227 液体系物流パイプ (LiquidSupplierPipeBlock の一般化版).
 * バケツ右クリックで対象液体を指定し、レンチ右クリックで設定解除する.
 * 役割ごとの動作は {@link LpLiquidPipeBlockEntity} を参照.
 */
public class LpLiquidPipeBlock extends BcnPipeBlock {

	private final LpLiquidKind kind;

	public LpLiquidPipeBlock(LpLiquidKind kind, Properties properties) {
		super(properties, true);
		this.kind = kind;
	}

	public LpLiquidKind kind() {
		return kind;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LpLiquidPipeBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide()
				|| !(level.getBlockEntity(pos) instanceof LpLiquidPipeBlockEntity be)) {
			return InteractionResult.SUCCESS;
		}
		if (stack.getItem() instanceof BcnWrenchItem) {
			be.setLiquid(null);
			be.setAmount(0);
			player.sendOverlayMessage(Component.literal("liquid filter cleared"));
			return InteractionResult.SUCCESS;
		}
		Fluid fluid = fluidOf(stack);
		if (fluid != null) {
			be.setLiquid(fluid);
			player.sendOverlayMessage(Component.literal("liquid: "
					+ BuiltInRegistries.FLUID.getKey(fluid).toString()));
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	private static Fluid fluidOf(ItemStack stack) {
		if (stack.is(Items.WATER_BUCKET)) {
			return Fluids.WATER;
		}
		if (stack.is(Items.LAVA_BUCKET)) {
			return Fluids.LAVA;
		}
		return null;
	}
}
