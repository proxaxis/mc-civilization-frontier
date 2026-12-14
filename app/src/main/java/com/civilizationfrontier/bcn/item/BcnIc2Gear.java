package com.civilizationfrontier.bcn.item;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;

/**
 * task-223 用: IC2 装備・ツール・武器・爆発物系アイテムの登録
 * (BcnItems とは別ファイルで管理).
 *
 * doc id の対応:
 * bcn:bronze_armor -> bronze_helmet/chestplate/leggings/boots,
 * bcn:hazmat_suit -> hazmat_helmet/chestplate/leggings/boots,
 * bcn:nano_suits -> nano_*, bcn:quantum_suits -> quantum_*.
 * その他の doc id は同名アイテム id と 1:1.
 */
public final class BcnIc2Gear {

	private BcnIc2Gear() {
	}

	// ---- 防具素材 ----

	private static ArmorMaterial armorMat(int durability, int helmet, int chest, int legs,
			int boots, int enchant, Holder<net.minecraft.sounds.SoundEvent> sound,
			float toughness, float kbr, String repairTag, ResourceKey<EquipmentAsset> asset) {
		Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
		defense.put(ArmorType.HELMET, helmet);
		defense.put(ArmorType.CHESTPLATE, chest);
		defense.put(ArmorType.LEGGINGS, legs);
		defense.put(ArmorType.BOOTS, boots);
		return new ArmorMaterial(durability, defense, enchant, sound, toughness, kbr,
				repairTagKey(repairTag), asset);
	}

	private static TagKey<Item> repairTagKey(String name) {
		return TagKey.create(Registries.ITEM,
				Identifier.fromNamespaceAndPath(Bcn.MOD_ID, "repairs/" + name));
	}

	private static final ArmorMaterial MAT_BRONZE = armorMat(15, 2, 6, 5, 2, 9,
			SoundEvents.ARMOR_EQUIP_COPPER, 0.0F, 0.0F, "bronze", EquipmentAssets.COPPER);
	private static final ArmorMaterial MAT_HAZMAT = armorMat(8, 1, 3, 2, 1, 5,
			SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, "rubber", EquipmentAssets.GOLD);
	private static final ArmorMaterial MAT_RUBBER = armorMat(10, 0, 0, 0, 1, 5,
			SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, "rubber", EquipmentAssets.LEATHER);
	private static final ArmorMaterial MAT_COMPOSITE = armorMat(40, 0, 8, 0, 0, 9,
			SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F, "iron", EquipmentAssets.IRON);
	private static final ArmorMaterial MAT_NANO = armorMat(27, 3, 8, 6, 3, 9,
			SoundEvents.ARMOR_EQUIP_DIAMOND, 3.0F, 0.05F, "diamond", EquipmentAssets.DIAMOND);
	private static final ArmorMaterial MAT_QUANTUM = armorMat(33, 4, 9, 7, 4, 10,
			SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.1F, "diamond", EquipmentAssets.NETHERITE);
	private static final ArmorMaterial MAT_IRON = armorMat(15, 2, 6, 5, 2, 9,
			SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, "iron", EquipmentAssets.IRON);

	// ---- ツール素材 (電動ツール用, 耐久は MJ 消費代替のため大きめ) ----

	private static ToolMaterial toolMat(TagKey<Block> incorrect, int durability, float speed,
			float attackBonus, int enchant, String repairTag) {
		return new ToolMaterial(incorrect, durability, speed, attackBonus, enchant,
				repairTagKey(repairTag));
	}

	private static final ToolMaterial TM_IRON = toolMat(BlockTags.INCORRECT_FOR_IRON_TOOL,
			800, 8.0F, 2.0F, 10, "iron");
	private static final ToolMaterial TM_DIAMOND = toolMat(BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
			1200, 10.0F, 3.0F, 10, "diamond");
	// ブロンズ: 性能は鉄相当・耐久は鉄 (250) の 1.25 倍 = 312
	private static final ToolMaterial TM_BRONZE = toolMat(BlockTags.INCORRECT_FOR_IRON_TOOL,
			312, 6.0F, 2.0F, 13, "bronze");

	// ---- 防具: ブロンズ ----

	public static final Item BRONZE_HELMET = register("bronze_helmet", Item::new,
			new Item.Properties().humanoidArmor(MAT_BRONZE, ArmorType.HELMET));
	public static final Item BRONZE_CHESTPLATE = register("bronze_chestplate", Item::new,
			new Item.Properties().humanoidArmor(MAT_BRONZE, ArmorType.CHESTPLATE));
	public static final Item BRONZE_LEGGINGS = register("bronze_leggings", Item::new,
			new Item.Properties().humanoidArmor(MAT_BRONZE, ArmorType.LEGGINGS));
	public static final Item BRONZE_BOOTS = register("bronze_boots", Item::new,
			new Item.Properties().humanoidArmor(MAT_BRONZE, ArmorType.BOOTS));

	// ---- 防具: HAZMAT (フル装備で火炎耐性) ----

	public static final Item HAZMAT_HELMET = register("hazmat_helmet",
			p -> new HazmatSuitItem(ArmorType.HELMET, p),
			new Item.Properties().humanoidArmor(MAT_HAZMAT, ArmorType.HELMET));
	public static final Item HAZMAT_CHESTPLATE = register("hazmat_chestplate",
			p -> new HazmatSuitItem(ArmorType.CHESTPLATE, p),
			new Item.Properties().humanoidArmor(MAT_HAZMAT, ArmorType.CHESTPLATE));
	public static final Item HAZMAT_LEGGINGS = register("hazmat_leggings",
			p -> new HazmatSuitItem(ArmorType.LEGGINGS, p),
			new Item.Properties().humanoidArmor(MAT_HAZMAT, ArmorType.LEGGINGS));
	public static final Item HAZMAT_BOOTS = register("hazmat_boots",
			p -> new HazmatSuitItem(ArmorType.BOOTS, p),
			new Item.Properties().humanoidArmor(MAT_HAZMAT, ArmorType.BOOTS));
	public static final Item RUBBER_BOOTS = register("rubber_boots",
			RubberBootsItem::new,
			new Item.Properties().humanoidArmor(MAT_RUBBER, ArmorType.BOOTS));

	// ---- 防具: コンポジット / 特殊 ----

	public static final Item COMPOSITE_VEST = register("composite_vest", Item::new,
			new Item.Properties().humanoidArmor(MAT_COMPOSITE, ArmorType.CHESTPLATE));
	public static final Item SOLAR_HELMET = register("solar_helmet", SolarHelmetItem::new,
			new Item.Properties().humanoidArmor(MAT_IRON, ArmorType.HELMET));
	public static final Item STATIC_BOOTS = register("static_boots", StaticBootsItem::new,
			new Item.Properties().humanoidArmor(MAT_IRON, ArmorType.BOOTS));

	// ---- 防具: 充電式 (ナノ / クアンタム) ----

	public static final Item NANO_HELMET = register("nano_helmet",
			p -> new MjArmorItem(100000, 51, 0x33CCCC, ArmorType.HELMET, p),
			new Item.Properties().humanoidArmor(MAT_NANO, ArmorType.HELMET));
	public static final Item NANO_CHESTPLATE = register("nano_chestplate",
			p -> new MjArmorItem(100000, 51, 0x33CCCC, ArmorType.CHESTPLATE, p),
			new Item.Properties().humanoidArmor(MAT_NANO, ArmorType.CHESTPLATE));
	public static final Item NANO_LEGGINGS = register("nano_leggings",
			p -> new MjArmorItem(100000, 51, 0x33CCCC, ArmorType.LEGGINGS, p),
			new Item.Properties().humanoidArmor(MAT_NANO, ArmorType.LEGGINGS));
	public static final Item NANO_BOOTS = register("nano_boots",
			p -> new MjArmorItem(100000, 51, 0x33CCCC, ArmorType.BOOTS, p),
			new Item.Properties().humanoidArmor(MAT_NANO, ArmorType.BOOTS));

	public static final Item QUANTUM_HELMET = register("quantum_helmet",
			p -> new MjArmorItem(1000000, 819, 0x8833CC, ArmorType.HELMET, p),
			new Item.Properties().humanoidArmor(MAT_QUANTUM, ArmorType.HELMET));
	public static final Item QUANTUM_CHESTPLATE = register("quantum_chestplate",
			p -> new MjArmorItem(1000000, 819, 0x8833CC, ArmorType.CHESTPLATE, p),
			new Item.Properties().humanoidArmor(MAT_QUANTUM, ArmorType.CHESTPLATE));
	public static final Item QUANTUM_LEGGINGS = register("quantum_leggings",
			p -> new MjArmorItem(1000000, 819, 0x8833CC, ArmorType.LEGGINGS, p),
			new Item.Properties().humanoidArmor(MAT_QUANTUM, ArmorType.LEGGINGS));
	public static final Item QUANTUM_BOOTS = register("quantum_boots",
			p -> new MjArmorItem(1000000, 819, 0x8833CC, ArmorType.BOOTS, p),
			new Item.Properties().humanoidArmor(MAT_QUANTUM, ArmorType.BOOTS));

	// ---- ジェットパック ----

	public static final Item JETPACK = register("jetpack",
			p -> new JetpackItem(0.12F, 0.45, p), new Item.Properties());
	public static final Item ELECTRIC_JETPACK = register("electric_jetpack",
			p -> new ElectricJetpackItem(60000, 51, p), new Item.Properties());

	// ---- ツール ----

	// ブロンズ製工具 (鉄相当の性能・耐久 1.25 倍)
	public static final Item BRONZE_SWORD = register("bronze_sword", Item::new,
			new Item.Properties().sword(TM_BRONZE, 3.0F, -2.4F));
	public static final Item BRONZE_PICKAXE = register("bronze_pickaxe", Item::new,
			new Item.Properties().pickaxe(TM_BRONZE, 1.0F, -2.8F));
	public static final Item BRONZE_AXE = register("bronze_axe", Item::new,
			new Item.Properties().axe(TM_BRONZE, 6.0F, -3.1F));
	public static final Item BRONZE_SHOVEL = register("bronze_shovel", Item::new,
			new Item.Properties().shovel(TM_BRONZE, 1.5F, -3.0F));
	public static final Item BRONZE_HOE = register("bronze_hoe", Item::new,
			new Item.Properties().hoe(TM_BRONZE, -2.0F, -1.0F));

	public static final Item MINING_DRILL = register("mining_drill",
			p -> new ElectricToolItem(24000, 13, 0xCCAA33, 8.0F, 50, p),
			new Item.Properties().pickaxe(TM_IRON, 2.0F, -2.8F));
	public static final Item DIAMOND_DRILL = register("diamond_drill",
			p -> new ElectricToolItem(40000, 51, 0x33CCCC, 10.0F, 80, p),
			new Item.Properties().pickaxe(TM_DIAMOND, 3.0F, -2.8F));
	public static final Item CHAIN_SAW = register("chain_saw",
			p -> new ElectricToolItem(24000, 13, 0xCCAA33, 8.0F, 50, p),
			new Item.Properties().axe(TM_IRON, 5.0F, -3.0F));
	public static final Item ELECTRIC_WRENCH = register("electric_wrench",
			p -> new ElectricWrenchItem(24000, 13, p), new Item.Properties());
	public static final Item ELECTRIC_HOE = register("electric_hoe",
			p -> new ElectricHoeItem(24000, 13, p), new Item.Properties());
	// treetap (手動版) は task-221 の BcnIc2Mats で登録済みのため重複登録しない
	public static final Item ELECTRIC_TREETAP = register("electric_treetap",
			p -> new ElectricTreetapItem(10000, 13, p), new Item.Properties());
	public static final Item MINING_LASER = register("mining_laser",
			p -> new MiningLaserItem(120000, 51, p), new Item.Properties());
	public static final Item NANO_SABER = register("nano_saber",
			p -> new NanoSaberItem(120000, 51, p),
			new Item.Properties().sword(TM_DIAMOND, 3.0F, -2.4F));
	public static final Item OD_SCANNER = register("od_scanner",
			p -> new OreScannerItem(6, 400, 10000, 13, p), new Item.Properties());
	public static final Item OV_SCANNER = register("ov_scanner",
			p -> new OreScannerItem(9, 800, 10000, 13, p), new Item.Properties());
	public static final Item EU_READER = register("eu_reader", EuReaderItem::new,
			new Item.Properties());
	public static final Item PAINTER = register("painter", PainterItem::new,
			new Item.Properties());
	public static final Item TOOLBOX = register("toolbox",
			net.minecraft.world.item.BundleItem::new,
			new Item.Properties().stacksTo(1));
	// inslation_cutter / frequency_transmitter も task-221 の BcnIc2Mats で登録済み

	// ---- 爆発物 ----

	public static final Item DYNAMITE = register("dynamite",
			p -> new DynamiteItem(false, p), new Item.Properties().stacksTo(16));
	public static final Item STICKY_DYNAMITE = register("sticky_dynamite",
			p -> new DynamiteItem(true, p), new Item.Properties().stacksTo(16));
	public static final Item DYNAMITE_O_MOTE = register("dynamite_o_mote",
			RemoteDetonatorItem::new, new Item.Properties());
	public static final Item INDUSTRIALTNT = register("industrialtnt",
			p -> new PlacedExplosiveItem(5.0F, 80, false, false, p),
			new Item.Properties().stacksTo(16));
	public static final Item NUKE = register("nuke",
			p -> new PlacedExplosiveItem(20.0F, 100, true, true, p),
			new Item.Properties().stacksTo(8));

	public static Item register(String name) {
		return register(name, Item::new, new Item.Properties());
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
		// 投擲/爆発系: 独自エンティティを持たず遅延起爆スケジューラで処理する
		// (クライアント renderer 登録を避ける設計 — task ルール).
		com.civilizationfrontier.bcn.entity.BcnIc2GearEntities.init();
	}
}
