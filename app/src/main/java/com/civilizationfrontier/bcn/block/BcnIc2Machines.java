package com.civilizationfrontier.bcn.block;

import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.block.entity.BcnIc2MachineEntities;
import com.civilizationfrontier.bcn.energy.MjPressure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

/**
 * task-222: IC2 機械・装置ブロックの登録 (BcnBlocks とは別ファイルで管理).
 * 動力は全て MJ (1EU=1MJ 換算). BlockEntity は BcnIc2MachineEntities で登録.
 *
 * 注意: bcn:machine / bcn:advanced_machine は task-221 が item 登録したため,
 * 筐体ブロックは machine_block / advanced_machine_block として登録 (報告参照).
 */
public final class BcnIc2Machines {

	private BcnIc2Machines() {
	}

	// --- 加工系 (汎用 MJ プロセッサ) ---
	public static final BcnIc2ProcessorBlock ELECTRIC_FURNACE = registerMachine("electric_furnace",
			p -> new BcnIc2ProcessorBlock(p, "electric_furnace", MjPressure.LV), machineProps());
	public static final BcnIc2ProcessorBlock INDUCTION_FURNACE = registerMachine("induction_furnace",
			p -> new BcnIc2ProcessorBlock(p, "induction_furnace", MjPressure.MV), machineProps());
	public static final BcnIc2ProcessorBlock ELECTROLYZER = registerMachine("electrolyzer",
			p -> new BcnIc2ProcessorBlock(p, "electrolyzer", MjPressure.LV), machineProps());
	public static final BcnIc2ProcessorBlock MASS_FABRICATOR = registerMachine("mass_fabricator",
			p -> new BcnIc2ProcessorBlock(p, "mass_fabricator", MjPressure.HV), machineProps());

	// --- 専用 BlockEntity 持ち機械 ---
	public static final BcnIronFurnaceBlock IRON_FURNACE = registerMachine("iron_furnace",
			BcnIronFurnaceBlock::new, machineProps());
	public static final BcnRecyclerBlock RECYCLER = registerMachine("recycler",
			BcnRecyclerBlock::new, machineProps());
	public static final BcnMinerBlock MINER = registerMachine("miner",
			BcnMinerBlock::new, machineProps());
	public static final BcnTerraformerBlock TERRAFORMER = registerMachine("terraformer",
			BcnTerraformerBlock::new, machineProps());
	public static final BcnTeslaCoilBlock TESLA_COIL = registerMachine("tesla_coil",
			BcnTeslaCoilBlock::new, machineProps());
	public static final BcnPersonalSafeBlock PERSONAL_SAFE = registerMachine("personal_safe",
			BcnPersonalSafeBlock::new, machineProps());
	public static final BcnCropMatronBlock CROP_MATRON = registerMachine("crop_matron",
			BcnCropMatronBlock::new, machineProps());

	// --- BlockEntity 無し装置・建材 ---
	public static final BcnTeleporterBlock TELEPORTER = registerMachine("teleporter",
			BcnTeleporterBlock::new, machineProps());
	public static final Block MINING_PIPE = registerMachine("mining_pipe", Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).noOcclusion());
	public static final Block LUMINATOR = registerMachine("luminator", Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
					.lightLevel(state -> 15).noOcclusion());
	public static final Block MAGNETIZER = registerMachine("magnetizer", Block::new, machineProps());
	public static final Block TRADE_O_MAT = registerMachine("trade_o_mat", Block::new, machineProps());
	// task-221 が item として bcn:machine / bcn:advanced_machine を登録済みのため
	// 筐体ブロックは IC2 本家の id (machine_block) で登録する (id 重複回避).
	public static final Block MACHINE_BLOCK = registerMachine("machine_block", Block::new, machineProps());
	public static final Block ADVANCED_MACHINE_BLOCK = registerMachine("advanced_machine_block", Block::new,
			machineProps().strength(8.0f, 60.0f));

	public static final BcnScaffoldBlock SCAFFOLD = registerMachine("scaffold", BcnScaffoldBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(0.5f).noOcclusion());
	public static final BcnScaffoldBlock IRON_SCAFFOLD = registerMachine("iron_scaffold", BcnScaffoldBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(1.0f).noOcclusion());

	public static final Block REINFORCED_STONE = registerMachine("reinforced_stone", Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(80.0f, 1500.0f)
					.requiresCorrectToolForDrops());
	public static final BcnReinforcedGlassBlock REINFORCED_GLASS = registerMachine("reinforced_glass",
			BcnReinforcedGlassBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5.0f, 1500.0f)
					.requiresCorrectToolForDrops());
	public static final BcnReinforcedDoorBlock REINFORCED_DOOR = registerMachine("reinforced_door",
			p -> new BcnReinforcedDoorBlock(BlockSetType.IRON, p),
			BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_DOOR).strength(10.0f, 1500.0f)
					.requiresCorrectToolForDrops().noOcclusion());

	// 建築用建材 (未硬化は通過可能・ドロップなし, ランダム tick または砂右クリックで硬化)
	public static final BcnFoamBlock CONSTRUCTION_FOAM = registerMachine("construction_foam",
			BcnFoamBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY).randomTicks().noOcclusion()
					.strength(1.5f));

	// --- アイテム (UUマター + TFBP ブループリント各種) ---
	public static final Item MATTER = registerItem("matter");
	public static final Item TFBP_CULTIVATION = registerItem("tfbp_cultivation");
	public static final Item TFBP_IRRIGATION = registerItem("tfbp_irrigation");
	public static final Item TFBP_DESERTIFICATION = registerItem("tfbp_desertification");
	public static final Item TFBP_CHILLING = registerItem("tfbp_chilling");
	public static final Item TFBP_FLATIFICATOR = registerItem("tfbp_flatificator");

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
	public static <T extends Block> T registerMachine(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		T block = registerBlock(name, factory, properties);
		registerBlockItem(name, block);
		return block;
	}

	/** ブロックを持たない素のアイテムの登録ヘルパ. */
	public static Item registerItem(String name) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
	}

	private static BlockBehaviour.Properties machineProps() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
				.requiresCorrectToolForDrops().mapColor(MapColor.METAL).sound(SoundType.METAL);
	}

	public static void init() {
		BcnIc2MachineEntities.init();
	}
}
