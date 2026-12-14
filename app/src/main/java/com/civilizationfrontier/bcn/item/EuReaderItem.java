package com.civilizationfrontier.bcn.item;

import java.util.Locale;

import com.civilizationfrontier.bcn.energy.block.entity.MjStorageBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * EUリーダー (task-223). 機械/蓄電器を右クリックで内部 MJ を表示.
 * 空中で右クリックすれば反対の手の充電池アイテム残量を表示する.
 */
public class EuReaderItem extends Item {

	public EuReaderItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockEntity be = level.getBlockEntity(ctx.getClickedPos());
		if (!(be instanceof MjStorageBlockEntity storage)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && ctx.getPlayer() != null) {
			ctx.getPlayer().sendSystemMessage(Component.literal(
					"[eu-reader] " + format(storage.energy()) + " MJ"));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			ItemStack other = player.getItemInHand(
					hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND
							: InteractionHand.MAIN_HAND);
			if (other.getItem() instanceof MjBatteryItem) {
				player.sendSystemMessage(Component.literal(
						"[eu-reader] " + format(MjBatteryItem.stored(other)) + " MJ"));
			} else {
				player.sendSystemMessage(Component.literal("[eu-reader] no battery"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static String format(double value) {
		return String.format(Locale.ROOT, "%,.0f", value);
	}
}
