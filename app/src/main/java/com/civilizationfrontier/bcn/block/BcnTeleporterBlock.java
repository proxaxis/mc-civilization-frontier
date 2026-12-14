package com.civilizationfrontier.bcn.block;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * テレポーター (簡易実装). 右クリックで同一ディメンション内の
 * 最も近い別のテレポーター直上へ転移する.
 * 設置位置は内部レジストリで追跡し、クリック時に無効エントリを掃除する.
 */
public class BcnTeleporterBlock extends Block {

	private static final Map<ResourceKey<Level>, Set<BlockPos>> REGISTRY = new ConcurrentHashMap<>();
	private static final double MAX_RANGE_SQ = 512.0 * 512.0;

	public BcnTeleporterBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState,
			boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide() && !state.is(oldState.getBlock())) {
			REGISTRY.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet())
					.add(pos.immutable());
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (level.isClientSide() || !(level instanceof ServerLevel server)) {
			return InteractionResult.SUCCESS;
		}
		Set<BlockPos> known = REGISTRY.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet());
		known.add(pos.immutable());
		known.removeIf(p -> !p.equals(pos) && !level.getBlockState(p).is(this));

		BlockPos best = null;
		double bestDist = MAX_RANGE_SQ;
		for (BlockPos p : known) {
			if (p.equals(pos)) {
				continue;
			}
			double d = p.distSqr(pos);
			if (d < bestDist) {
				bestDist = d;
				best = p;
			}
		}
		if (best == null) {
			player.sendSystemMessage(Component.literal("No linked teleporter in range"));
			return InteractionResult.SUCCESS;
		}
		if (player instanceof ServerPlayer sp) {
			sp.teleportTo(server, best.getX() + 0.5, best.getY() + 1.0, best.getZ() + 0.5,
					java.util.Set.of(), player.getYRot(), player.getXRot(), false);
		}
		return InteractionResult.SUCCESS;
	}
}
