package com.civilizationfrontier.bcn.item;

import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** task-221 用: IC2 素材・部品・セル系アイテムの登録 (BcnItems とは別ファイルで管理). */
public final class BcnIc2Mats {

	private BcnIc2Mats() {
	}

	// ===== 回路・マシン基礎部品 =====
	public static final Item ELECTRONIC_CIRCUIT = register("electronic_circuit");
	public static final Item ADVANCED_CIRCUIT = register("advanced_circuit");
	public static final Item MACHINE = register("machine");
	public static final Item ADVANCED_MACHINE = register("advanced_machine");

	// ===== 素材・板 =====
	public static final Item ADVANCED_ALLOY = register("advanced_alloy");
	public static final Item MIXED_METAL_INGOT = register("mixed_metal_ingot");
	public static final Item CARBON_PLATE = register("carbon_plate");
	public static final Item RAW_CARBON_FIBLE = register("raw_carbon_fible");
	public static final Item RAW_CARBON_MESH = register("raw_carbon_mesh");
	public static final Item DENSE_COPPER_PLATE = register("dense_copper_plate");
	public static final Item IRIDIUM_ORE = register("iridium_ore");
	public static final Item IRIDIUM_PLATE = register("iridium_plate");
	public static final Item REFINED_URANIUM = register("refined_uranium");
	public static final Item RUBBER_SHEET = register("rubber_sheet");
	public static final Item IRON_FENCE = register("iron_fence");

	// ===== 粉・球 =====
	public static final Item CLAY_DUST = register("clay_dust");
	public static final Item COAL_DUST = register("coal_dust");
	public static final Item SMALL_PILE_OF_IRON_DUST = register("small_pile_of_iron_dust");
	public static final Item BRONZE_DUST = register("bronze_dust");
	public static final Item COAL_BALL = register("coal_ball");
	public static final Item COMPRESSED_COAL_BALL = register("compressed_coal_ball");
	public static final Item H_COAL = register("h_coal");
	public static final Item PLANTBALL = register("plantball");
	public static final Item COMPRESSED_PLANTS = register("compressed_plants");

	// ===== セル系 (IC2 準拠で stack 16) =====
	public static final Item EMPTY_CELL = registerCell("empty_cell");
	public static final Item WATER_CELL = registerCell("water_cell");
	public static final Item LAVA_CELL = registerCell("lava_cell");
	public static final Item BIO_CELL = registerCell("bio_cell");
	public static final Item BIOFUEL_CELL = registerCell("biofuel_cell");
	public static final Item COALFUEL_CELL = registerCell("coalfuel_cell");
	public static final Item H_COAL_CELL = registerCell("h_coal_cell");
	public static final Item ELECTROLYZED_WATER_CELL = registerCell("electrolyzed_water_cell");
	public static final Item HYDRATION_CELL = registerCell("hydration_cell");
	public static final Item COMPRESSD_AIR_CELL = registerCell("compressd_air_cell");
	public static final Item COOLING_CELL = registerCell("cooling_cell");
	public static final Item URANIUM_CELL = registerCell("uranium_cell");
	public static final Item NEAR_DEPLETED_URANIUM_CELL = registerCell("near_depleted_uranium_cell");
	public static final Item DEPLETED_ISOTOPE_CELL = registerCell("depleted_isotope_cell");
	public static final Item RE_ENRICHED_URANIUM_CELL = registerCell("re_enriched_uranium_cell");

	// ===== 原子炉部品 =====
	public static final Item INTEGRATED_HEAT_DISPERSER = register("integrated_heat_disperser");
	public static final Item INTEGRATED_REACTOR_PLATING = register("integrated_reactor_plating");
	public static final Item REACTOR_CHAMBER = register("reactor_chamber");

	// ===== アップグレードモジュール =====
	public static final Item OVERCLOCKER_UPGRADE = register("overclocker_upgrade",
			Item::new, new Item.Properties().stacksTo(16));
	public static final Item TRANSFORMER_UPGRADE = register("transformer_upgrade",
			Item::new, new Item.Properties().stacksTo(16));
	public static final Item ENERGY_STORAGE_UPGRADE = register("energy_storage_upgrade",
			Item::new, new Item.Properties().stacksTo(16));
	public static final Item EJECTER_UPGRADE = register("ejecter_upgrade",
			Item::new, new Item.Properties().stacksTo(16));

	// ===== CF 関連 =====
	public static final Item CF_PELLET = register("cf_pellet");
	public static final Item CF_SPRAYER = register("cf_sprayer", Item::new, new Item.Properties().stacksTo(1));
	public static final Item CF_PACK = register("cf_pack", Item::new, new Item.Properties().stacksTo(1));

	// ===== その他部品 =====
	public static final Item SCRAP = register("scrap");
	public static final Item SCRAP_BOX = register("scrap_box");
	// industrial_credit は BcnIc2Extra (task-224) 側で登録済みのためここでは登録しない (二重登録防止)
	public static final Item FREQUENCY_TRANSMITTER = register("frequency_transmitter",
			Item::new, new Item.Properties().stacksTo(1));
	public static final Item INSLATION_CUTTER = register("inslation_cutter",
			Item::new, new Item.Properties().stacksTo(1));
	public static final Item TREETAP = register("treetap", Item::new, new Item.Properties().stacksTo(1));
	public static final Item EMPTY_TFBP = register("empty_tfbp", Item::new, new Item.Properties().stacksTo(16));

	public static Item register(String name) {
		return register(name, Item::new, new Item.Properties());
	}

	public static Item registerCell(String name) {
		return register(name, Item::new, new Item.Properties().stacksTo(16));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
	}
}
