package com.civilizationfrontier.bcn.lp;

import com.civilizationfrontier.bcn.item.BcnItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * task-227: LP 系ツールアイテム群.
 * 全て簡易実装 — GUI はなく、右クリックでステータス表示/設定を行う.
 */
final class LpTools {
	private LpTools() {
	}
}

/** ネットワークモニター. パイプ/装置を右クリで状態表示. */
class LpMonitorItem extends Item {

	LpMonitorItem(Properties properties) {
		super(properties);
	}

	static String describe(BlockEntity be) {
		if (be instanceof LogisticsPipeBlockEntity lp) {
			int mods = 0;
			for (ItemStack m : lp.modules()) {
				if (!m.isEmpty()) {
					mods++;
				}
			}
			String f = lp.filter().isEmpty() ? "-" : lp.filter().getItem().toString();
			return String.format("%s power=%.0f/%.0f modules=%d transit=%d filter=%s",
					lp.kind(), lp.power(), LogisticsPipeBlockEntity.POWER_CAPACITY, mods,
					lp.transit().size(), f);
		}
		if (be instanceof LpLiquidPipeBlockEntity lq) {
			String fl = lq.liquid() == null ? "-"
					: net.minecraft.core.registries.BuiltInRegistries.FLUID
							.getKey(lq.liquid()).toString();
			return String.format("%s power=%.0f/%.0f liquid=%s amount=%d",
					lq.role(), lq.power(), LpLiquidPipeBlockEntity.POWER_CAPACITY, fl,
					lq.amount());
		}
		if (be instanceof LpPowerJunctionBlockEntity j) {
			return String.format("LP junction: %.0f / %.0f", j.stored(), j.capacity());
		}
		if (be instanceof LpTableBlockEntity t) {
			return t.describe();
		}
		if (be instanceof LpSecurityStationBlockEntity s) {
			return "station #" + s.stationId() + " authorized=" + s.authorized();
		}
		return null;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockEntity be = level.getBlockEntity(ctx.getClickedPos());
		String desc = describe(be);
		if (desc == null) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			Player player = ctx.getPlayer();
			if (player != null) {
				player.sendOverlayMessage(Component.literal(desc));
			}
		}
		return InteractionResult.SUCCESS;
	}
}

/** アップグレーダー. ロジパイプを右クリでモジュール一覧、スニーク右クリで全取り外し. */
class LpUpgradeManagerItem extends Item {

	LpUpgradeManagerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		if (!(level.getBlockEntity(pos) instanceof LogisticsPipeBlockEntity lp)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		Player player = ctx.getPlayer();
		if (player != null && player.isShiftKeyDown()) {
			int n = 0;
			for (ItemStack m = lp.popModule(); !m.isEmpty(); m = lp.popModule()) {
				m.remove(DataComponents.CUSTOM_DATA);
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5,
						pos.getZ() + 0.5, m);
				n++;
			}
			player.sendOverlayMessage(Component.literal("ejected " + n + " module(s)"));
		} else if (player != null) {
			StringBuilder sb = new StringBuilder("modules:");
			for (ItemStack m : lp.modules()) {
				if (!m.isEmpty()) {
					sb.append(' ').append(m.getItem().toString());
				}
			}
			player.sendOverlayMessage(Component.literal(sb.toString()));
		}
		return InteractionResult.SUCCESS;
	}
}

/** パイプコントローラー. モニター+アップグレーダーの統合 (表示+スニークで取り外し). */
class LpPipeControllerItem extends Item {

	LpPipeControllerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockEntity be = level.getBlockEntity(pos);
		String desc = LpMonitorItem.describe(be);
		if (desc == null) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		Player player = ctx.getPlayer();
		if (player == null) {
			return InteractionResult.SUCCESS;
		}
		player.sendOverlayMessage(Component.literal(desc));
		if (player.isShiftKeyDown() && be instanceof LogisticsPipeBlockEntity lp) {
			int n = 0;
			for (ItemStack m = lp.popModule(); !m.isEmpty(); m = lp.popModule()) {
				m.remove(DataComponents.CUSTOM_DATA);
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5,
						pos.getZ() + 0.5, m);
				n++;
			}
			if (n > 0) {
				player.sendOverlayMessage(Component.literal("ejected " + n + " module(s)"));
			}
		}
		return InteractionResult.SUCCESS;
	}
}

/** リクエストディスク. 要求パイプを右クリで要求内容の読み書きをする. */
class LpDiskItem extends Item {

	LpDiskItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		if (!(level.getBlockEntity(ctx.getClickedPos()) instanceof LogisticsPipeBlockEntity lp)
				|| lp.kind() != LpKind.REQUEST) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		ItemStack disk = ctx.getItemInHand();
		Player player = ctx.getPlayer();
		ItemStack stored = disk.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
				.copyTag().read("req", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		if (stored.isEmpty()) {
			if (lp.filter().isEmpty()) {
				if (player != null) {
					player.sendOverlayMessage(Component.literal("disk: nothing to store"));
				}
				return InteractionResult.SUCCESS;
			}
			ItemStack copy = lp.filter().copy();
			CustomData.update(DataComponents.CUSTOM_DATA, disk,
					tag -> tag.store("req", ItemStack.CODEC, copy));
			if (player != null) {
				player.sendOverlayMessage(Component.literal(
						"disk stored: " + copy.getItem().toString()));
			}
		} else {
			lp.setFilter(stored);
			if (player != null) {
				player.sendOverlayMessage(Component.literal(
						"disk applied: " + stored.getItem().toString()));
			}
		}
		return InteractionResult.SUCCESS;
	}
}

/** サインクリエイター (耐久 101). ロジパイプ右クリで設定内容を表示する. */
class LpSignCreatorItem extends Item {

	LpSignCreatorItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		if (!(level.getBlockEntity(ctx.getClickedPos()) instanceof LogisticsPipeBlockEntity lp)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		Player player = ctx.getPlayer();
		if (player != null) {
			String f = lp.filter().isEmpty() ? "-" : lp.filter().getItem().toString();
			player.sendOverlayMessage(Component.literal(
					"sign: " + lp.kind() + " filter=" + f));
			ctx.getItemInHand().hurtAndBreak(1, player, ctx.getHand());
		}
		return InteractionResult.SUCCESS;
	}
}

/** パイプの初期化ツール. ロジパイプ右クリでフィルタ/カード設定を消す. */
class LpResetPipeItem extends Item {

	LpResetPipeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		if (!(level.getBlockEntity(ctx.getClickedPos()) instanceof LogisticsPipeBlockEntity lp)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			lp.setFilter(ItemStack.EMPTY);
			if (lp instanceof LpExtraPipeBlockEntity extra) {
				extra.setCardId(0);
			}
			Player player = ctx.getPlayer();
			if (player != null) {
				player.sendOverlayMessage(Component.literal("pipe reset"));
			}
		}
		return InteractionResult.SUCCESS;
	}
}

/** モジュールの初期化ツール. chassis を右クリでモジュールを全取り出し (設定消去済み). */
class LpResetModuleItem extends Item {

	LpResetModuleItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		if (!(level.getBlockEntity(pos) instanceof LogisticsPipeBlockEntity lp)
				|| !lp.kind().isChassis()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			int n = 0;
			for (ItemStack m = lp.popModule(); !m.isEmpty(); m = lp.popModule()) {
				m.remove(DataComponents.CUSTOM_DATA);
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5,
						pos.getZ() + 0.5, m);
				n++;
			}
			Player player = ctx.getPlayer();
			if (player != null) {
				player.sendOverlayMessage(Component.literal("reset " + n + " module(s)"));
			}
		}
		return InteractionResult.SUCCESS;
	}
}
