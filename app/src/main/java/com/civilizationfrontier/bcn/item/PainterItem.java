package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * ペインター (task-223). スニーク右クリックで 16 色を巡回し
 * (色は custom_data 保持)、羊毛や絶縁ワイヤーを右クリックで染色する.
 */
public class PainterItem extends Item {

	private static final String TAG_COLOR = "color";

	public PainterItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	public static DyeColor color(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		int idx = data == null ? 0 : data.copyTag().getIntOr(TAG_COLOR, 0);
		return DyeColor.byId(idx & 15);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			DyeColor next = DyeColor.byId((color(stack).getId() + 1) & 15);
			CustomData.update(DataComponents.CUSTOM_DATA, stack,
					tag -> tag.putInt(TAG_COLOR, next.getId()));
			player.sendSystemMessage(
					Component.literal("[painter] " + next.getName()));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = level.getBlockState(pos);
		Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		if (id == null) {
			return InteractionResult.PASS;
		}
		String path = id.getPath();
		DyeColor color = color(ctx.getItemInHand());
		Identifier targetId = null;
		if (id.getNamespace().equals("minecraft") && path.endsWith("_wool")) {
			targetId = Identifier.fromNamespaceAndPath("minecraft", color.getName() + "_wool");
		} else if (id.getNamespace().equals("bcn") && path.startsWith("insulated_wire_")) {
			targetId = Identifier.fromNamespaceAndPath("bcn",
					"insulated_wire_" + color.getName());
		}
		if (targetId == null) {
			return InteractionResult.PASS;
		}
		Block target = BuiltInRegistries.BLOCK.getValue(targetId);
		if (target == state.getBlock()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, target.defaultBlockState(), Block.UPDATE_ALL);
		}
		return InteractionResult.SUCCESS;
	}
}
