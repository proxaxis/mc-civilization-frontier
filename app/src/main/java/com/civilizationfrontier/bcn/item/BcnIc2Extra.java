package com.civilizationfrontier.bcn.item;

import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

/**
 * task-224 用: IC2 飲料・食品・雑多アイテムの登録 (BcnItems とは別ファイルで管理).
 *
 * - 酒造マグ: BoozeBarrelBlockEntity が出力する既存マグ (mug_rum/mug_rum_aged/mug_youngster/
 *   mug_beer/mug_ale/mug_black_stuff, BcnItems 登録済み) に加えて、
 *   IC2 の熟成軸 (watery/lite/strong/thick/stodge) とアルコール比率軸
 *   (soup/alcfree/white/dark/full/black) のバリアント、仕込液 brew、竜血酒 dragonblood を登録する.
 * - コーヒー系 3 種 (mug_cold_coffee/mug_coffee/mug_dark_coffee) は BcnItems 登録済み.
 * - industrial_credit は金貨換算用の無機能コイン.
 */
public final class BcnIc2Extra {

	public static final Item INDUSTRIAL_CREDIT = register("industrial_credit", Item::new, new Item.Properties());

	// ---- 麦酒 熟成軸 (BoozeBarrel 既存: youngster/beer/ale) ----

	/** 仕込液. 発酵開始直後の未完成品. */
	public static final Item MUG_BREW = registerMug("mug_brew",
			effect(MobEffects.STRENGTH, 300, 0, 0.5F),
			effect(MobEffects.NAUSEA, 200, 0, 0.3F));
	/** 水っぽい. 薄まった麦酒. */
	public static final Item MUG_WATERY = registerMug("mug_watery",
			effect(MobEffects.STRENGTH, 300, 0, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 300, 0, 1.0F));
	/** 薄い. */
	public static final Item MUG_LITE = registerMug("mug_lite",
			effect(MobEffects.STRENGTH, 900, 0, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 900, 0, 1.0F));
	/** 強めの. */
	public static final Item MUG_STRONG = registerMug("mug_strong",
			effect(MobEffects.STRENGTH, 1600, 1, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 1600, 1, 1.0F),
			effect(MobEffects.RESISTANCE, 800, 0, 1.0F));
	/** 濃厚な. */
	public static final Item MUG_THICK = registerMug("mug_thick",
			effect(MobEffects.STRENGTH, 2000, 1, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 2000, 1, 1.0F),
			effect(MobEffects.RESISTANCE, 1000, 1, 1.0F),
			effect(MobEffects.NAUSEA, 400, 0, 1.0F));
	/** 特濃の. */
	public static final Item MUG_STODGE = registerMug("mug_stodge",
			effect(MobEffects.STRENGTH, 2400, 2, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 2400, 2, 1.0F),
			effect(MobEffects.RESISTANCE, 1200, 1, 1.0F),
			effect(MobEffects.SLOWNESS, 1200, 0, 1.0F),
			effect(MobEffects.NAUSEA, 600, 0, 1.0F));
	/** 竜血酒. 最長熟成の極上麦酒. */
	public static final Item MUG_DRAGONBLOOD = registerMug("mug_dragonblood",
			effect(MobEffects.STRENGTH, 3600, 2, 1.0F),
			effect(MobEffects.RESISTANCE, 2400, 2, 1.0F),
			effect(MobEffects.HASTE, 2400, 1, 1.0F),
			effect(MobEffects.NAUSEA, 900, 0, 1.0F),
			effect(MobEffects.BLINDNESS, 400, 0, 0.5F));

	// ---- 麦酒 アルコール比率軸 (soup/alcfree/white/無印/dark/full/black) ----

	/** スープ. ほぼアルコール分の無い軽食扱い. */
	public static final Item MUG_SOUP = registerMug("mug_soup",
			effect(MobEffects.REGENERATION, 200, 0, 1.0F));
	/** ノンアルコール. */
	public static final Item MUG_ALCFREE = registerMug("mug_alcfree",
			effect(MobEffects.STRENGTH, 600, 0, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 600, 0, 1.0F));
	/** ホワイト. */
	public static final Item MUG_WHITE = registerMug("mug_white",
			effect(MobEffects.STRENGTH, 1200, 0, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 1200, 0, 1.0F),
			effect(MobEffects.NAUSEA, 300, 0, 0.5F));
	/** ダーク. */
	public static final Item MUG_DARK = registerMug("mug_dark",
			effect(MobEffects.STRENGTH, 1800, 1, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 1800, 1, 1.0F),
			effect(MobEffects.RESISTANCE, 900, 0, 1.0F),
			effect(MobEffects.NAUSEA, 500, 0, 1.0F));
	/** フル. */
	public static final Item MUG_FULL = registerMug("mug_full",
			effect(MobEffects.STRENGTH, 2100, 1, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 2100, 1, 1.0F),
			effect(MobEffects.RESISTANCE, 1200, 1, 1.0F),
			effect(MobEffects.SLOWNESS, 600, 0, 1.0F),
			effect(MobEffects.NAUSEA, 700, 0, 1.0F));
	/** ブラック. 比率 7 の最強酒. 強い副作用付き. */
	public static final Item MUG_BLACK = registerMug("mug_black",
			effect(MobEffects.STRENGTH, 2400, 2, 1.0F),
			effect(MobEffects.MINING_FATIGUE, 2400, 2, 1.0F),
			effect(MobEffects.RESISTANCE, 1500, 1, 1.0F),
			effect(MobEffects.NAUSEA, 900, 0, 1.0F),
			effect(MobEffects.BLINDNESS, 600, 0, 0.5F),
			effect(MobEffects.POISON, 300, 0, 0.5F));

	private BcnIc2Extra() {
	}

	public static Item register(String name) {
		return register(name, Item::new, new Item.Properties());
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	/** 飲料マグの登録. 飲用で効果を付与し、空のマグカップが返る (BcnItems.registerMug と同等). */
	private static Item registerMug(String name, ConsumeEffect... effects) {
		Consumable.Builder builder = Consumables.defaultDrink().consumeSeconds(1.6F);
		for (ConsumeEffect effect : effects) builder.onConsume(effect);
		return register(name, Item::new, new Item.Properties().stacksTo(16)
				.usingConvertsTo(BcnItems.STONE_MUG)
				.component(DataComponents.CONSUMABLE, builder.build())
				.component(DataComponents.FOOD, new FoodProperties(0, 0.0F, true)));
	}

	private static ApplyStatusEffectsConsumeEffect effect(Holder<MobEffect> mobEffect, int ticks, int amplifier, float probability) {
		return new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(mobEffect, ticks, amplifier), probability);
	}

	public static void init() {
	}
}
