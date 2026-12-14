package com.civilizationfrontier.bcn.item;

import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.block.entity.ItemPipeBlockEntity;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** task-228 用: BuildCraft 残件アイテムの登録 (BcnItems とは別ファイルで管理). */
public final class BcnBcExtraItems {

	private BcnBcExtraItems() {
	}

	/** 素の赤石ゲート. パイプに装着すると信号 ON 時のみ隣接コンテナから抽出する. */
	public static final Item GATE = register("gate",
			p -> new GateItem(GateItem.Kind.AND, p), new Item.Properties());

	// ---- パイプ部品 ----
	public static final Item PIPE_SEALANT = register("pipe_sealant");
	public static final Item LENS = register("lens");
	public static final Item FILTER = register("filter");

	public static Item register(String name) {
		return register(name, Item::new, new Item.Properties());
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static boolean isGateMod(ItemStack stack) {
		return stack.is(BcnItems.GATE_MOD_CLOCK_TIMER)
				|| stack.is(BcnItems.GATE_MOD_REDSTONE_FADER)
				|| stack.is(BcnItems.GATE_MOD_AUTARCHIC_PULSAR)
				|| stack.is(BcnItems.GATE_MOD_LIGHT_SENSOR);
	}

	public static void init() {
		// gate_mod (BcnItems 登録済みの素 item) を「モジュール組込み済みゲート」として
		// パイプへ装着できるようにする. assembly_table で素ゲート+素材から作る仕様.
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!isGateMod(stack)) {
				return InteractionResult.PASS;
			}
			if (!(level.getBlockEntity(hitResult.getBlockPos()) instanceof ItemPipeBlockEntity pipe)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide() && pipe.gate().isEmpty()) {
				pipe.setGate("and");
				level.playSound(null, hitResult.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM,
						SoundSource.BLOCKS, 1.0F, 1.0F);
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}
}
