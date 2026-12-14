package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.item.MjBatteryItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 電動ドライバー (sonic_screwdriver).
 * MJ を内蔵する充電式工具で、{@link com.civilizationfrontier.bcn.item.BcnWrenchItem}
 * と同様に facing プロパティを持つブロックを右クリックで回転する.
 * 使用 1 回につき 10 MJ を消費し、残量が無くても回転自体は動作する (簡易).
 * 充電は charging_bench またはバッテリーボックス経由.
 */
public class BcnSonicScrewdriverItem extends MjBatteryItem {

	private static final int COST_PER_USE = 10;

	public BcnSonicScrewdriverItem(Properties properties) {
		super(2000, 100, true, 0x55AAFF, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = level.getBlockState(pos);
		for (Property<?> property : state.getProperties()) {
			if (!"facing".equals(property.getName())) {
				continue;
			}
			if (!(property instanceof EnumProperty<?> ep) || ep.getValueClass() != Direction.class) {
				continue;
			}
			if (!level.isClientSide()) {
				Direction current = (Direction) state.getValue(ep);
				Direction next = Direction.values()[(current.ordinal() + 1) % Direction.values().length];
				@SuppressWarnings({"unchecked", "rawtypes"})
				BlockState rotated = state.setValue((EnumProperty) ep, next);
				level.setBlock(pos, rotated, Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				ItemStack held = ctx.getItemInHand();
				extract(held, COST_PER_USE);
			}
			return InteractionResult.SUCCESS;
		}
		return super.useOn(ctx);
	}
}
