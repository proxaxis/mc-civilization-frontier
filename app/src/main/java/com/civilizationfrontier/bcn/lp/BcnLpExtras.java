package com.civilizationfrontier.bcn.lp;

import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.item.BcnItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** task-227 用: LogisticsPipes 残件 (モジュール/液体系パイプ/装置) の登録. */
public final class BcnLpExtras {

	private BcnLpExtras() {
	}

	// ---- 追加物流パイプ ----

	public static final LpExtraPipeBlock PIPE_SATELLITE = register("satellite_logistics_pipe",
			p -> new LpExtraPipeBlock(LpKind.SATELLITE, p), pipeProps());
	public static final LpExtraPipeBlock PIPE_FIREWALL = register("logistics_firewall_pipe",
			p -> new LpExtraPipeBlock(LpKind.FIREWALL, p), pipeProps());
	public static final LpExtraPipeBlock PIPE_ENTRANCE = register("logistics_system_entrance_pipe",
			p -> new LpExtraPipeBlock(LpKind.ENTRANCE, p), pipeProps());
	public static final LpExtraPipeBlock PIPE_DESTINATION = register(
			"logistics_system_destination_pipe",
			p -> new LpExtraPipeBlock(LpKind.DESTINATION, p), pipeProps());
	public static final LpExtraPipeBlock PIPE_INV_CONNECTOR = register(
			"logistics_inventory_system_connector",
			p -> new LpExtraPipeBlock(LpKind.INV_CONNECTOR, p), pipeProps());
	public static final LpExtraPipeBlock PIPE_UNROUTED = register("unrouted_transport_pipe",
			p -> new LpExtraPipeBlock(LpKind.UNROUTED, p), pipeProps());

	// ---- 液体系物流パイプ ----

	public static final LpLiquidPipeBlock PIPE_LIQUID_BASIC = register(
			"logistics_liquid_basic_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.BASIC, p), pipeProps());
	public static final LpLiquidPipeBlock PIPE_LIQUID_CONNECTOR = register(
			"logistics_liquid_connector_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.CONNECTOR, p), pipeProps());
	public static final LpLiquidPipeBlock PIPE_LIQUID_EXTRACTOR = register(
			"logistics_liquid_extractor_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.EXTRACTOR, p), pipeProps());
	public static final LpLiquidPipeBlock PIPE_LIQUID_INSERTION = register(
			"logistics_liquid_insertion_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.INSERTION, p), pipeProps());
	public static final LpLiquidPipeBlock PIPE_LIQUID_PROVIDER = register(
			"logistics_liquid_provider_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.PROVIDER, p), pipeProps());
	public static final LpLiquidPipeBlock PIPE_LIQUID_REQUEST = register(
			"logistics_liquid_request_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.REQUEST, p), pipeProps());
	public static final LpLiquidPipeBlock PIPE_LIQUID_SATELLITE = register(
			"logistics_liquid_satellite_pipe",
			p -> new LpLiquidPipeBlock(LpLiquidKind.SATELLITE, p), pipeProps());

	// ---- 装置 ----

	public static final LpPowerJunctionBlock LOGISTICS_POWER_JUNCTION = register(
			"logistics_power_junction",
			p -> new LpPowerJunctionBlock(2_000_000, p), machineProps());
	public static final LpPowerJunctionBlock LOGISTICS_EU_POWER_PROVIDER = register(
			"logistics_eu_power_provider",
			p -> new LpPowerJunctionBlock(500_000, p), machineProps());
	public static final LpPowerJunctionBlock LOGISTICS_RF_POWER_PROVIDER = register(
			"logistics_rf_power_provider",
			p -> new LpPowerJunctionBlock(500_000, p), machineProps());
	public static final LpTableBlock LOGISTICS_CRAFTING_TABLE = register(
			"logistics_crafting_table",
			p -> new LpTableBlock(LpTableKind.CRAFTING, p), machineProps());
	public static final LpTableBlock LOGISTICS_FUZZY_CRAFTING_TABLE = register(
			"logistics_fuzzy_crafting_table",
			p -> new LpTableBlock(LpTableKind.FUZZY, p), machineProps());
	public static final LpTableBlock LOGISTICS_REQUEST_TABLE = register(
			"logistics_request_table",
			p -> new LpTableBlock(LpTableKind.REQUEST, p), machineProps());
	public static final LpSecurityStationBlock LOGISTIC_SECURITY_STATION = register(
			"logistic_security_station", LpSecurityStationBlock::new, machineProps());

	// ---- モジュール ----

	public static final Item MODULE_ADVANCED_EXTRACTOR = registerItem(
			"advanced_extractor_module",
			p -> new LpModuleItem(LpModule.ADVANCED_EXTRACTOR, p), new Item.Properties());
	public static final Item MODULE_MOD_SINK = registerItem("mod_based_itemsink_module",
			p -> new LpModuleItem(LpModule.MOD_SINK, p), new Item.Properties());
	public static final Item MODULE_CREATIVE_TAB_SINK = registerItem(
			"creative_tab_based_itemsink_module",
			p -> new LpModuleItem(LpModule.CREATIVE_TAB_SINK, p), new Item.Properties());
	public static final Item MODULE_OREDICT_SINK = registerItem("oredict_itemsink_module",
			p -> new LpModuleItem(LpModule.OREDICT_SINK, p), new Item.Properties());
	public static final Item MODULE_ENCHANTMENT_SINK = registerItem("enchantment_sink_module",
			p -> new LpModuleItem(LpModule.ENCHANTMENT_SINK, p), new Item.Properties());
	public static final Item MODULE_ELECTRIC_BUFFER = registerItem("electric_buffer_module",
			p -> new LpModuleItem(LpModule.ELECTRIC_BUFFER, p), new Item.Properties());
	public static final Item MODULE_ELECTRIC_MANAGER = registerItem("electric_manage_module",
			p -> new LpModuleItem(LpModule.ELECTRIC_MANAGER, p), new Item.Properties());
	public static final Item MODULE_DRONE_TERMINUS = registerItem("drone_terminus_module",
			p -> new LpModuleItem(LpModule.DRONE_TERMINUS, p), new Item.Properties());

	// ---- アップグレードチップ (chassis モジュールスロットへ装着) ----

	public static final Item UPGRADE_FUZZY = registerItem("fuzzy_upgrade",
			p -> new LpModuleItem(LpModule.UPG_FUZZY, p), new Item.Properties());
	public static final Item UPGRADE_ITEM_SPEED = registerItem("item_speed_upgrade",
			p -> new LpModuleItem(LpModule.UPG_ITEM_SPEED, p), new Item.Properties());
	public static final Item UPGRADE_PLACEMENT_RULES = registerItem("placement_rules_upgrade",
			p -> new LpModuleItem(LpModule.UPG_PLACEMENT, p), new Item.Properties());
	public static final Item UPGRADE_SNEAKY_COMBINATION = registerItem(
			"sneaky_combination_upgrade",
			p -> new LpModuleItem(LpModule.UPG_SNEAKY_COMBO, p), new Item.Properties());
	public static final Item UPGRADE_CRAFTING_BYPRODUCT = registerItem(
			"crafting_byproduct_extracting_upgrade",
			p -> new LpModuleItem(LpModule.UPG_BYPRODUCT, p), new Item.Properties());
	public static final Item UPGRADE_FLUID_CRAFTING = registerItem("fluid_crafting_upgrade",
			p -> new LpModuleItem(LpModule.UPG_FLUID_CRAFT, p), new Item.Properties());
	public static final Item UPGRADE_ADVANCED_SATELLITE = registerItem(
			"advanced_satellite_upgrade",
			p -> new LpModuleItem(LpModule.UPG_SATELLITE, p), new Item.Properties());

	// ---- ツール ----

	public static final Item NETWORK_MONITOR = registerItem("network_monitor",
			LpMonitorItem::new, new Item.Properties().stacksTo(1));
	public static final Item UPGRADE_MANAGER = registerItem("upgrade_manager",
			LpUpgradeManagerItem::new, new Item.Properties().stacksTo(1));
	public static final Item LOGISTICS_PIPE_CONTROLLER = registerItem(
			"logistics_pipe_controller",
			LpPipeControllerItem::new, new Item.Properties().stacksTo(1));
	public static final Item LOGISTICS_DISK = registerItem("logistics_disk",
			LpDiskItem::new, new Item.Properties().stacksTo(1));
	public static final Item CRAFTING_SIGN_CREATOR = registerItem("crafting_sign_creator",
			LpSignCreatorItem::new, new Item.Properties().durability(101).stacksTo(1));
	public static final Item RESET_PIPE = registerItem("reset_pipe",
			LpResetPipeItem::new, new Item.Properties().stacksTo(1));
	public static final Item RESET_MODULE = registerItem("reset_module",
			LpResetModuleItem::new, new Item.Properties().stacksTo(1));

	// ---- 登録ユーティリティ ----

	public static Item registerItem(String name) {
		return registerItem(name, Item::new, new Item.Properties());
	}

	public static Item registerItem(String name, Function<Item.Properties, Item> factory,
			Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static <T extends Block> T registerBlock(String name,
			Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Bcn.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static Item registerBlockItem(String name, Block block) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key,
				new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
	}

	public static <T extends Block> T register(String name,
			Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties properties) {
		T block = registerBlock(name, factory, properties);
		registerBlockItem(name, block);
		return block;
	}

	private static BlockBehaviour.Properties pipeProps() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).noOcclusion();
	}

	private static BlockBehaviour.Properties machineProps() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
				.requiresCorrectToolForDrops();
	}

	public static void init() {
		BcnLpExtraEntities.init();
		registerCardAndGlassesHooks();
	}

	/**
	 * 周波数カード (item_card) のペア登録と HUD 眼鏡 (hud_glasses) の簡易内蔵表示.
	 * どちらも素の Item 登録のため、ブロック側ではなく UseBlockCallback で機能を持たせる.
	 */
	private static void registerCardAndGlassesHooks() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);
			BlockPos pos = hitResult.getBlockPos();
			BlockEntity be = level.getBlockEntity(pos);
			if (stack.is(BcnItems.ITEM_CARD) && be instanceof LpExtraPipeBlockEntity extra
					&& (extra.kind() == LpKind.ENTRANCE || extra.kind() == LpKind.DESTINATION
							|| extra.kind() == LpKind.INV_CONNECTOR)) {
				if (!level.isClientSide()) {
					int id = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
							.copyTag().getIntOr("card", 0);
					if (id == 0) {
						id = 1 + level.getRandom().nextInt(Integer.MAX_VALUE);
						int assigned = id;
						CustomData.update(DataComponents.CUSTOM_DATA, stack,
								tag -> tag.putInt("card", assigned));
					}
					extra.setCardId(id);
					player.sendOverlayMessage(Component.literal("paired card #" + id));
				}
				return InteractionResult.SUCCESS;
			}
			// nano_hopper: ロジパイプの隣接コンテナから 1 個吸い出す簡易漏斗
			if (stack.is(BcnItems.NANO_HOPPER)
					&& be instanceof com.civilizationfrontier.bcn.block.entity.ItemPipeBlockEntity) {
				if (!level.isClientSide()) {
					var fc = LogisticsNetwork.attachedContainer(level, pos);
					ItemStack taken = ItemStack.EMPTY;
					if (fc != null) {
						var c = fc.container();
						for (int i = 0; i < c.getContainerSize(); i++) {
							ItemStack s = c.getItem(i);
							if (!s.isEmpty()) {
								taken = c.removeItem(i, 1);
								break;
							}
						}
					}
					if (taken.isEmpty()) {
						player.sendOverlayMessage(Component.literal("nano hopper: nothing"));
					} else {
						if (!player.getInventory().add(taken)) {
							Containers.dropItemStack(level, pos.getX() + 0.5,
									pos.getY() + 0.5, pos.getZ() + 0.5, taken);
						}
						player.sendOverlayMessage(
								Component.literal("nano hopper: " + taken.getItem().toString()));
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (stack.is(BcnItems.HUD_GLASSES) && be != null) {
				String desc = LpMonitorItem.describe(be);
				if (desc == null) {
					return InteractionResult.PASS;
				}
				if (!level.isClientSide()) {
					player.sendOverlayMessage(Component.literal(desc));
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}
}
