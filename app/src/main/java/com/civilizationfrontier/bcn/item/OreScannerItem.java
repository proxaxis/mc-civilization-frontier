package com.civilizationfrontier.bcn.item;

import java.util.Map;
import java.util.TreeMap;

import com.civilizationfrontier.bcn.Bcn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * OD/OV スキャナー (task-223). 右クリックで周辺の鉱石ブロックを
 * 検出し、種類別の個数と最近傍の座標をチャット表示する.
 * OD は半径 6, OV は半径 9 で 1 回あたり 400 MJ / 800 MJ を消費.
 */
public class OreScannerItem extends MjPoweredItem {

	private final int range;
	private final int cost;

	public OreScannerItem(int range, int cost, int capacity, int rate, Properties properties) {
		super(capacity, rate, 0xFFAA00, properties.useCooldown(0.5F));
		this.range = range;
		this.cost = cost;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!hasCharge(stack, cost)) {
			return InteractionResult.FAIL;
		}
		if (!level.isClientSide()) {
			drain(stack, cost);
			report(level, player);
		}
		return InteractionResult.SUCCESS;
	}

	private void report(Level level, Player player) {
		BlockPos center = player.blockPosition();
		Map<String, Integer> counts = new TreeMap<>();
		BlockPos nearest = null;
		double nearestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range),
				center.offset(range, range / 2, range))) {
			BlockState state = level.getBlockState(pos);
			if (!isOre(state)) {
				continue;
			}
			String name = nameOf(state);
			counts.merge(name, 1, Integer::sum);
			double dist = pos.distSqr(center);
			if (dist < nearestDist) {
				nearestDist = dist;
				nearest = pos.immutable();
			}
		}
		if (counts.isEmpty()) {
			player.sendSystemMessage(Component.literal("[scanner] no ore in range " + range));
			return;
		}
		for (Map.Entry<String, Integer> e : counts.entrySet()) {
			player.sendSystemMessage(Component.literal(
					"[scanner] " + e.getKey() + " x" + e.getValue()));
		}
		if (nearest != null) {
			player.sendSystemMessage(Component.literal("[scanner] nearest: " + nearest.getX()
					+ " " + nearest.getY() + " " + nearest.getZ()));
		}
	}

	private static boolean isOre(BlockState state) {
		if (state.is(net.minecraft.tags.BlockTags.ORES)) {
			return true;
		}
		net.minecraft.resources.Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		return id != null && Bcn.MOD_ID.equals(id.getNamespace())
				&& id.getPath().endsWith("_ore");
	}

	private static String nameOf(BlockState state) {
		net.minecraft.resources.Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		return id != null ? id.getPath() : "?";
	}
}
