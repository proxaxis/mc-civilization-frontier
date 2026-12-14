package com.civilizationfrontier.bcn.block;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.block.entity.BcnPrDeviceEntities;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** task-226 用: Project:Red 照明・機械・チューブ系ブロック/アイテムの登録 (BcnBlocks とは別ファイルで管理). */
public final class BcnPrDevices {

	private BcnPrDevices() {
	}

	// ---- 照明 ----

	public static final Map<DyeColor, BcnLampBlock> LAMP = registerLamps("lamp", false);
	public static final Map<DyeColor, BcnLampBlock> INVERTED_LAMP = registerLamps("inverted_lamp", true);
	public static final BcnLampBlock LANTERN = registerLamp("lantern", false);
	public static final BcnLampBlock INVERTED_LANTERN = registerLamp("inverted_lantern", true);
	public static final BcnLampBlock CAGE_LAMP = registerLamp("cage_lamp", false);
	public static final BcnLampBlock INVERTED_CAGE_LAMP = registerLamp("inverted_cage_lamp", true);
	public static final BcnLampBlock FIXTURE = registerLamp("fixture", false);
	public static final BcnLampBlock INVERTED_FIXTURE = registerLamp("inverted_fixture", true);
	public static final BcnLampBlock FALLOUT_LIGHT = registerLamp("fallout_light", false);
	public static final BcnLampBlock INVERTED_FALLOUT_LIGHT = registerLamp("inverted_fallout_light", true);
	public static final BcnIllumarButtonBlock ILLUMAR_BUTTON = registerDevice("illumar_button",
			p -> new BcnIllumarButtonBlock(p, false), buttonProps());
	public static final BcnIllumarButtonBlock ILLUMAR_FEEDBACK_BUTTON = registerDevice(
			"illumar_feedback_button", p -> new BcnIllumarButtonBlock(p, true), buttonProps());

	// ---- 機械 (Mechanical) ----

	public static final BcnPrMachineBlock BLOCK_BREAKER = machine("block_breaker",
			BcnPrMachineBlock.Kind.BLOCK_BREAKER);
	public static final BcnPrMachineBlock DEPLOYER = machine("deployer", BcnPrMachineBlock.Kind.DEPLOYER);
	public static final BcnPrMachineBlock EJECTOR = machine("ejector", BcnPrMachineBlock.Kind.EJECTOR);
	public static final BcnPrMachineBlock FILTER = machine("filter_machine", BcnPrMachineBlock.Kind.FILTER);
	public static final BcnPrMachineBlock IGNITER = machine("igniter", BcnPrMachineBlock.Kind.IGNITER);
	public static final BcnPrMachineBlock ITEM_DETECTOR = machine("item_detector",
			BcnPrMachineBlock.Kind.ITEM_DETECTOR);
	public static final BcnPrMachineBlock TRANSPOSER = machine("transposer",
			BcnPrMachineBlock.Kind.TRANSPOSER);
	public static final BcnPrMachineBlock BUFFER = machine("buffer", BcnPrMachineBlock.Kind.BUFFER);
	public static final BcnPrMachineBlock RELAY = machine("relay", BcnPrMachineBlock.Kind.RELAY);
	public static final BcnPrMachineBlock REGULATOR = machine("regulator",
			BcnPrMachineBlock.Kind.REGULATOR);
	public static final BcnPrMachineBlock MANAGER = machine("manager", BcnPrMachineBlock.Kind.MANAGER);
	public static final BcnPrMachineBlock SORTING_MACHINE = machine("sorting_machine",
			BcnPrMachineBlock.Kind.SORTING_MACHINE);
	public static final BcnPrMachineBlock SORTRON = machine("sortron", BcnPrMachineBlock.Kind.SORTRON);
	public static final BcnPrMachineBlock RETRIEVER = machine("retriever",
			BcnPrMachineBlock.Kind.RETRIEVER);

	// ---- チューブ ----

	public static final BcnPrTubeBlock PNEUMATIC_TUBE = registerDevice("pneumatic_tube",
			p -> new BcnPrTubeBlock(p, false, false), tubeProps());
	public static final BcnPrTubeBlock RESTRICTION_TUBE = registerDevice("restriction_tube",
			p -> new BcnPrTubeBlock(p, true, false), tubeProps());
	public static final BcnPrTubeBlock TUBE_FRAME = registerDevice("tube_frame",
			p -> new BcnPrTubeBlock(p, false, false), tubeProps());
	public static final BcnPrTubeBlock REDSTONE_TUBE_FRAME = registerDevice("redstone_tube_frame",
			p -> new BcnPrTubeBlock(p, false, true), tubeProps());
	public static final BcnFrameBlock SUPPORT_FRAME = registerDevice("support_frame",
			BcnFrameBlock::new, BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD).noOcclusion().strength(0.5F));

	// ---- Blulectric (青電力 = MJ 代用) ----

	public static final BcnPrBlulectricBlock BLULECTRIC_FURNACE = blulectric("blulectric_furnace",
			BcnPrBlulectricBlock.Kind.BLULECTRIC_FURNACE);
	public static final BcnPrBlulectricBlock BLULECTRIC_TRANSFORMER = blulectric(
			"blulectric_transformer", BcnPrBlulectricBlock.Kind.TRANSFORMER);
	public static final BcnPrBlulectricBlock CHARGING_BENCH = blulectric("charging_bench",
			BcnPrBlulectricBlock.Kind.CHARGING_BENCH);
	public static final BcnPrBlulectricBlock THERMOPILE = blulectric("thermopile",
			BcnPrBlulectricBlock.Kind.THERMOPILE);
	public static final BcnPrBlulectricBlock KINETIC_GENERATOR = blulectric("kinetic_generator",
			BcnPrBlulectricBlock.Kind.KINETIC_GENERATOR);
	public static final BcnPrBusBlock BUS_CONVERTER = bus("bus_converter",
			BcnPrBusBlock.Kind.CONVERTER);
	public static final BcnPrBusBlock BUS_INPUT_PANEL = bus("bus_input_panel",
			BcnPrBusBlock.Kind.INPUT_PANEL);
	public static final BcnPrBusBlock BUS_RANDOMIZER = bus("bus_randomizer",
			BcnPrBusBlock.Kind.RANDOMIZER);
	public static final BcnPrBusBlock BUS_TRANSCEIVER = bus("bus_transceiver",
			BcnPrBusBlock.Kind.TRANSCEIVER);

	// ---- アイテム ----

	public static final Item BLULECTRIC_MOTOR = registerItem("blulectric_motor");
	public static final Item WOODEN_WINDMILL = registerItem("wooden_windmill");
	public static final Item WOODEN_WIND_TURBINE = registerItem("wooden_wind_turbine");
	public static final Item SONIC_SCREWDRIVER = registerItem("sonic_screwdriver",
			BcnSonicScrewdriverItem::new, new Item.Properties());

	// ---- 登録ヘルパ ----

	private static Map<DyeColor, BcnLampBlock> registerLamps(String prefix, boolean inverted) {
		Map<DyeColor, BcnLampBlock> map = new EnumMap<>(DyeColor.class);
		for (DyeColor color : DyeColor.values()) {
			String name = prefix + "_" + color.getName();
			map.put(color, registerDevice(name, p -> new BcnLampBlock(p, color, inverted),
					lampProps().mapColor(color.getMapColor())));
		}
		return Map.copyOf(map);
	}

	private static BcnLampBlock registerLamp(String name, boolean inverted) {
		return registerDevice(name, p -> new BcnLampBlock(p, null, inverted), lampProps());
	}

	private static BcnPrMachineBlock machine(String name, BcnPrMachineBlock.Kind kind) {
		return registerDevice(name, p -> new BcnPrMachineBlock(p, kind), machineProps());
	}

	private static BcnPrBlulectricBlock blulectric(String name, BcnPrBlulectricBlock.Kind kind) {
		return registerDevice(name, p -> new BcnPrBlulectricBlock(p, kind), machineProps());
	}

	private static BcnPrBusBlock bus(String name, BcnPrBusBlock.Kind kind) {
		return registerDevice(name, p -> new BcnPrBusBlock(p, kind), machineProps());
	}

	private static BlockBehaviour.Properties lampProps() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
				.mapColor(MapColor.QUARTZ)
				.lightLevel(s -> s.getValue(BcnLampBlock.LIT) ? 15 : 0)
				.strength(0.5F);
	}

	private static BlockBehaviour.Properties buttonProps() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE)
				.noCollision()
				.noOcclusion()
				.strength(0.5F)
				.lightLevel(s -> s.getValue(BcnIllumarButtonBlock.LIT) ? 15 : 0)
				.pushReaction(PushReaction.POPPED);
	}

	private static BlockBehaviour.Properties tubeProps() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
				.noOcclusion()
				.strength(0.3F);
	}

	private static BlockBehaviour.Properties machineProps() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).requiresCorrectToolForDrops();
	}

	public static <T extends Block> T registerBlock(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Bcn.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static Item registerBlockItem(String name, Block block) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key,
				new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
	}

	/** ブロック + BlockItem をまとめて登録する. */
	public static <T extends Block> T registerDevice(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		T block = registerBlock(name, factory, properties);
		registerBlockItem(name, block);
		return block;
	}

	public static Item registerItem(String name) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
	}

	public static Item registerItem(String name, Function<Item.Properties, Item> factory,
			Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
		BcnPrDeviceEntities.init();
	}
}
