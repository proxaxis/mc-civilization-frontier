package com.civilizationfrontier.bcn.item;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.block.BcnIcGateBlock;
import com.civilizationfrontier.bcn.block.BcnWireBlock;
import com.civilizationfrontier.bcn.block.entity.IcGateBlockEntity;
import com.civilizationfrontier.bcn.worldgen.BcnPrWorldgen;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

/** task-225 用: Project:Red 素材・ウェハー・回路部品の登録 (BcnItems とは別ファイルで管理). */
public final class BcnPrParts {

	private BcnPrParts() {
	}

	// ---- ツール素材 ----

	/** 宝石ツール素材: 耐久500, 採掘速度=ダイヤ並, 採掘レベル=鉄 (obsidian 不可). */
	private static ToolMaterial gemMaterial(String repairTagPath) {
		return new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 8.0F, 3.0F, 10,
				TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", repairTagPath)));
	}

	private static final ToolMaterial RUBY_MAT = gemMaterial("gems/ruby");
	private static final ToolMaterial SAPPHIRE_MAT = gemMaterial("gems/sapphire");
	private static final ToolMaterial GREEN_SAPPHIRE_MAT = gemMaterial("gems/green_sapphire");
	private static final ToolMaterial PERIDOT_MAT = gemMaterial("gems/peridot");

	/** アサメ用の銀素材 (鉄相当). */
	private static final ToolMaterial SILVER_MAT = new ToolMaterial(
			BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, 14,
			TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/silver")));

	// ---- 新規ブロック ----

	public static final Block GREEN_SAPPHIRE_ORE = registerBlock("green_sapphire_ore",
			BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE).requiresCorrectToolForDrops());
	public static final Block DEEPSLATE_GREEN_SAPPHIRE_ORE = registerBlock("deepslate_green_sapphire_ore",
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).requiresCorrectToolForDrops());

	/** 青合金ワイヤー. 青電力は未実装のため、当面は赤合金ワイヤーと同じ RS 伝播機構を共有する. */
	public static final Block BLUE_ALLOY_WIRE = registerBlock("blue_alloy_wire", BcnWireBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_BLUE)
					.noCollision()
					.noOcclusion()
					.strength(0.1F)
					.pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));

	// フレーム付き配線 (独立簡易ブロック: 中空にも設置できる柱型ブロック)
	public static final Block FRAMED_RED_ALLOY_WIRE = registerBlock("framed_red_alloy_wire", framedProps());
	public static final Block FRAMED_BUNDLED_CABLE = registerBlock("framed_bundled_cable", framedProps());
	public static final Block JACKETED_BLUEWIRE = registerBlock("jacketed_bluewire", framedProps());
	public static final Map<DyeColor, Block> FRAMED_INSULATED_WIRE = registerFramedInsulatedWires();

	// チューブ兼用フレーム (機能ブロックとして BcnPrDevices で登録)

	// 装飾ブロック
	public static final Block MARBLE_BRICK = registerBlock("marble_brick",
			BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.STONE_BRICKS)
					.requiresCorrectToolForDrops());
	public static final Block BASALT_BRICK = registerBlock("basalt_brick",
			BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.STONE_BRICKS)
					.requiresCorrectToolForDrops());

	// ---- BlockItem ----

	public static final Item GREEN_SAPPHIRE_ORE_ITEM = registerBlockItem("green_sapphire_ore", GREEN_SAPPHIRE_ORE);
	public static final Item DEEPSLATE_GREEN_SAPPHIRE_ORE_ITEM = registerBlockItem(
			"deepslate_green_sapphire_ore", DEEPSLATE_GREEN_SAPPHIRE_ORE);
	public static final Item BLUE_ALLOY_WIRE_ITEM = registerBlockItem("blue_alloy_wire", BLUE_ALLOY_WIRE);
	public static final Item FRAMED_RED_ALLOY_WIRE_ITEM = registerBlockItem("framed_red_alloy_wire",
			FRAMED_RED_ALLOY_WIRE);
	public static final Item FRAMED_BUNDLED_CABLE_ITEM = registerBlockItem("framed_bundled_cable",
			FRAMED_BUNDLED_CABLE);
	public static final Item JACKETED_BLUEWIRE_ITEM = registerBlockItem("jacketed_bluewire", JACKETED_BLUEWIRE);
	public static final Map<DyeColor, Item> FRAMED_INSULATED_WIRE_ITEM = registerFramedInsulatedWireItems();
	// tube_frame / redstone_tube_frame の BlockItem は BcnPrDevices.registerDevice が登録済み
	public static final Item MARBLE_BRICK_ITEM = registerBlockItem("marble_brick", MARBLE_BRICK);
	public static final Item BASALT_BRICK_ITEM = registerBlockItem("basalt_brick", BASALT_BRICK);

	// ---- 中間素材 (PR 正規名. 既存 plate 系アイテムの別名として相互変換レシピを持つ) ----

	public static final Item DEVIATING_LILY_SEEDS = register("deviating_lily_seeds");

	public static final Item STONE_WAFER = register("stone_wafer"); // 既存: plate
	public static final Item STONE_WIRE = register("stone_wire"); // 既存: conductive_plate
	public static final Item STONE_REDWIRE = register("stone_redwire"); // 既存: wired_plate
	public static final Item STONE_BUNDLE = register("stone_bundle"); // 既存: bundled_plate
	public static final Item SILICON_WAFER = register("silicon_wafer"); // 既存: silicon
	public static final Item RED_DOPED_WAFER = register("red_doped_wafer"); // 既存: infused_silicon
	public static final Item BLUE_DOPED_WAFER = register("blue_doped_wafer"); // 既存: electro_silicon
	public static final Item RED_ALLOY_WIRE = register("red_alloy_wire"); // 既存: redwire (ブロック)
	public static final Item GREEN_SAPPHIRE = register("green_sapphire"); // 既存: peridot (lang も Green Sapphire)

	// ---- 中間素材 (新規) ----

	public static final Item STONE_ROD = register("stone_rod");
	public static final Item STONE_SAW = register("stone_saw",
			p -> new BcnHandsawItem(false, p), new Item.Properties());
	public static final Item WOOL_CARD = register("wool_card", Item::new,
			new Item.Properties().stacksTo(1).durability(64));
	public static final Item FINE_COPPER_WIRE = register("fine_copper_wire");
	public static final Item FINE_IRON_WIRE = register("fine_iron_wire");
	public static final Item HOLLOW_COVER = register("hollow_cover");

	// ---- ツール ----

	public static final Item SICKCLE = register("sickcle", BcnSickleItem::new,
			new Item.Properties().hoe(ToolMaterial.IRON, -2.0F, 0.0F));
	public static final Item ATHAME = register("athame", BcnAthameItem::new,
			new Item.Properties().sword(SILVER_MAT, 0.0F, -2.4F));

	// 宝石ツール一式 (sword/pickaxe/axe/shovel/hoe, 鉄〜ダイヤ中間性能)
	public static final Item RUBY_SWORD = register("ruby_sword", Item::new, new Item.Properties().sword(RUBY_MAT, 3.0F, -2.4F));
	public static final Item RUBY_PICKAXE = register("ruby_pickaxe", Item::new, new Item.Properties().pickaxe(RUBY_MAT, 1.0F, -2.8F));
	public static final Item RUBY_AXE = register("ruby_axe", Item::new, new Item.Properties().axe(RUBY_MAT, 5.0F, -3.0F));
	public static final Item RUBY_SHOVEL = register("ruby_shovel", Item::new, new Item.Properties().shovel(RUBY_MAT, 1.5F, -3.0F));
	public static final Item RUBY_HOE = register("ruby_hoe", Item::new, new Item.Properties().hoe(RUBY_MAT, -2.0F, 0.0F));

	public static final Item SAPPHIRE_SWORD = register("sapphire_sword", Item::new, new Item.Properties().sword(SAPPHIRE_MAT, 3.0F, -2.4F));
	public static final Item SAPPHIRE_PICKAXE = register("sapphire_pickaxe", Item::new, new Item.Properties().pickaxe(SAPPHIRE_MAT, 1.0F, -2.8F));
	public static final Item SAPPHIRE_AXE = register("sapphire_axe", Item::new, new Item.Properties().axe(SAPPHIRE_MAT, 5.0F, -3.0F));
	public static final Item SAPPHIRE_SHOVEL = register("sapphire_shovel", Item::new, new Item.Properties().shovel(SAPPHIRE_MAT, 1.5F, -3.0F));
	public static final Item SAPPHIRE_HOE = register("sapphire_hoe", Item::new, new Item.Properties().hoe(SAPPHIRE_MAT, -2.0F, 0.0F));

	public static final Item GREEN_SAPPHIRE_SWORD = register("green_sapphire_sword", Item::new, new Item.Properties().sword(GREEN_SAPPHIRE_MAT, 3.0F, -2.4F));
	public static final Item GREEN_SAPPHIRE_PICKAXE = register("green_sapphire_pickaxe", Item::new, new Item.Properties().pickaxe(GREEN_SAPPHIRE_MAT, 1.0F, -2.8F));
	public static final Item GREEN_SAPPHIRE_AXE = register("green_sapphire_axe", Item::new, new Item.Properties().axe(GREEN_SAPPHIRE_MAT, 5.0F, -3.0F));
	public static final Item GREEN_SAPPHIRE_SHOVEL = register("green_sapphire_shovel", Item::new, new Item.Properties().shovel(GREEN_SAPPHIRE_MAT, 1.5F, -3.0F));
	public static final Item GREEN_SAPPHIRE_HOE = register("green_sapphire_hoe", Item::new, new Item.Properties().hoe(GREEN_SAPPHIRE_MAT, -2.0F, 0.0F));

	public static final Item PERIDOT_SWORD = register("peridot_sword", Item::new, new Item.Properties().sword(PERIDOT_MAT, 3.0F, -2.4F));
	public static final Item PERIDOT_PICKAXE = register("peridot_pickaxe", Item::new, new Item.Properties().pickaxe(PERIDOT_MAT, 1.0F, -2.8F));
	public static final Item PERIDOT_AXE = register("peridot_axe", Item::new, new Item.Properties().axe(PERIDOT_MAT, 5.0F, -3.0F));
	public static final Item PERIDOT_SHOVEL = register("peridot_shovel", Item::new, new Item.Properties().shovel(PERIDOT_MAT, 1.5F, -3.0F));
	public static final Item PERIDOT_HOE = register("peridot_hoe", Item::new, new Item.Properties().hoe(PERIDOT_MAT, -2.0F, 0.0F));

	// ---- IC 回路素子 (ic_gate のセル) ----
	// 端子マスク: front=1 back=2 left=4 right=8

	private static final int F = IcGateBlockEntity.SIDE_FRONT;
	private static final int B = IcGateBlockEntity.SIDE_BACK;
	private static final int L = IcGateBlockEntity.SIDE_LEFT;
	private static final int R = IcGateBlockEntity.SIDE_RIGHT;

	// 基本論理セル — 既存の真値表実装 (IcGateBlockEntity#truth) にマップ済み
	public static final Item NOT_CELL = registerCell("not_cell", "not", B, F | L | R);
	public static final Item OR_CELL = registerCell("or_cell", "or", L | R | B, F);
	public static final Item NOR_CELL = registerCell("nor_cell", "nor", L | R | B, F);
	public static final Item AND_CELL = registerCell("and_cell", "and", L | R | B, F);
	public static final Item NAND_CELL = registerCell("nand_cell", "nand", L | R | B, F);
	public static final Item XOR_CELL = registerCell("xor_cell", "xor", L | R, F);
	public static final Item XNOR_CELL = registerCell("xnor_cell", "xnor", L | R, F);
	public static final Item BUFFER_CELL = registerCell("buffer_cell", "buffer", B, F | L | R);
	public static final Item INVERT_CELL = registerCell("invert_cell", "not", B, F | L | R);
	public static final Item RS_LATCH_CELL = registerCell("rs_latch_cell", "rs_latch", L | R, F | B);
	public static final Item TOGGLE_LATCH = registerCell("toggle_latch", "t_latch", L | R, F | B);

	// 拡張素子 — 登録 + ic_gate 差し込み対応 (セル種別の専用ロジックは未実装. data で配線可)
	public static final Item NULL_CELL = registerCell("null_cell", "null_cell", F | B | L | R, F | B | L | R);
	public static final Item STACKING_LATCH = registerCell("stacking_latch", "stacking_latch", F | L | R, B);
	public static final Item TRANSPARENT_LATCH = registerCell("transparent_latch", "transparent_latch", F | L, B | R);
	public static final Item PULSE_FORMER = registerCell("pulse_former", "pulse_former", B, F);
	public static final Item REPEATER = registerCell("repeater", "repeater", B, F);
	public static final Item RANDOMIZER = registerCell("randomizer", "randomizer", B, F | L | R);
	public static final Item COMPARATOR = registerCell("comparator", "comparator", L | R, B);
	public static final Item COUNTER = registerCell("counter", "counter", L | R, F | B);
	public static final Item MULTIPLEXER = registerCell("multiplexer", "multiplexer", L | R | B, F);
	public static final Item REDSTONE_SEQUENCER = registerCell("redstone_sequencer", "redstone_sequencer", 0, F | B | L | R);
	public static final Item REDSTONE_TIMER = registerCell("redstone_timer", "redstone_timer", F | B | L | R, F | B | L | R);
	public static final Item STATE_CELL = registerCell("state_cell", "state_cell", F | L, B | R);
	public static final Item SYNCHRONIZER = registerCell("synchronizer", "synchronizer", F | L | R, B);
	public static final Item LIGHT_SENSOR = registerCell("light_sensor", "light_sensor", 0, F | B | L | R);
	public static final Item RAIN_SENSOR = registerCell("rain_sensor", "rain_sensor", 0, F | B | L | R);
	public static final Item SEGMENT_DISPLAY = registerCell("segment_display", "segment_display", L | R | B, 0);
	public static final Item BUS_TRANSCEIVER = registerCell("bus_transceiver_cell", "bus_transceiver", F | B | L | R, F | B);
	public static final Item BUS_RANDOMIZER = registerCell("bus_randomizer_cell", "bus_randomizer", F | L | R, B);
	public static final Item BUS_CONVERTER = registerCell("bus_converter_cell", "bus_converter", F | B, L | R | B);
	public static final Item BUS_INPUT_PANEL = registerCell("bus_input_panel_cell", "bus_input_panel", B, F);

	// ---- 登録ヘルパ ----

	public static Item register(String name) {
		return register(name, Item::new, new Item.Properties());
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static Item registerCell(String name, String cellType, int inMask, int outMask) {
		return register(name, p -> new IcCellItem(cellType, inMask, outMask, p), new Item.Properties());
	}

	public static Block registerBlock(String name, BlockBehaviour.Properties properties) {
		return registerBlock(name, Block::new, properties);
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

	private static BlockBehaviour.Properties framedProps() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD)
				.noOcclusion()
				.strength(0.5F);
	}

	private static Map<DyeColor, Block> registerFramedInsulatedWires() {
		Map<DyeColor, Block> map = new EnumMap<>(DyeColor.class);
		for (DyeColor color : DyeColor.values()) {
			map.put(color, registerBlock("framed_insulated_wire_" + color.getName(), framedProps()));
		}
		return Map.copyOf(map);
	}

	private static Map<DyeColor, Item> registerFramedInsulatedWireItems() {
		Map<DyeColor, Item> map = new EnumMap<>(DyeColor.class);
		for (DyeColor color : DyeColor.values()) {
			map.put(color, registerBlockItem("framed_insulated_wire_" + color.getName(),
					FRAMED_INSULATED_WIRE.get(color)));
		}
		return Map.copyOf(map);
	}

	// ---- init ----

	public static void init() {
		BcnPrWorldgen.init();
		UseBlockCallback.EVENT.register(BcnPrParts::onUseIcGateWithCell);
	}

	/**
	 * セルアイテムで ic_gate を右クリックした時、既存の BlockItem 受付 (BcnGateBlock) と
	 * 同じ経路でセルを追加する. 既存実装が扱うのは GateType のみなので、cell 素子は
	 * Fabric の UseBlockCallback で横から挿入する (BcnIcGateBlock は共有ファイルで編集不可).
	 */
	private static InteractionResult onUseIcGateWithCell(Player player, Level level, InteractionHand hand,
			BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof IcCellItem cell)) {
			return InteractionResult.PASS;
		}
		BlockPos pos = hit.getBlockPos();
		if (!(level.getBlockState(pos).getBlock() instanceof BcnIcGateBlock gateBlock)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof IcGateBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (be.cells().size() >= IcGateBlockEntity.MAX_CELLS) {
			player.sendOverlayMessage(Component.literal("IC cells full (" + IcGateBlockEntity.MAX_CELLS + ")"));
			return InteractionResult.SUCCESS;
		}
		be.cells().add(new IcGateBlockEntity.Cell(cell.cellType(), cell.inMask(), cell.outMask(), -1));
		be.setChanged();
		level.scheduleTick(pos, gateBlock, 2);
		player.sendOverlayMessage(Component.literal(
				"IC cell " + be.cells().size() + "/" + IcGateBlockEntity.MAX_CELLS + ": " + cell.cellType()));
		return InteractionResult.SUCCESS;
	}
}
