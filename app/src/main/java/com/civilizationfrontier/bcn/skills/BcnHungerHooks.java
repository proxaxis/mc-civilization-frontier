package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.Bcn;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Hunger-related skill hooks:
 *  - Deep Mana: saturation cap extension (see mixin/FoodDataMixin)
 *  - Mana Circulation: spell exhaust cost refund (registered here when spell_engine is present)
 *  - Merciful Supply: exhaustion accumulation discount (see mixin/PlayerMixin)
 *  - Mana Shield: damage -> exhaustion conversion while bcn:mana_shield effect is active
 *    (see mixin/LivingEntityMixin)
 *  - Equipment requirements: CASTING_ATTEMPT veto for shield/dagger/mace/legendary
 *    weapon gated spells (see SpellEquipmentRequirements)
 */
public final class BcnHungerHooks {
	/** Damage fraction converted to exhaustion while mana_shield is active. */
	public static final float MANA_SHIELD_ABSORB = 0.30f;
	/** Exhaustion charged per point of damage absorbed (4.0 exhaustion == 1 food level). */
	public static final float MANA_SHIELD_EXHAUST_PER_DAMAGE = 4.0f;

	public static Holder<MobEffect> MANA_SHIELD;

	private BcnHungerHooks() {
	}

	public static void init() {
		Registry.register(BuiltInRegistries.MOB_EFFECT, Bcn.id("mana_shield"),
				new MobEffect(MobEffectCategory.BENEFICIAL, 0x3fa9f5) {
				});
		MANA_SHIELD = BuiltInRegistries.MOB_EFFECT.get(Bcn.id("mana_shield")).orElseThrow();

		if (FabricLoader.getInstance().isModLoaded("spell_engine")) {
			SpellCostDiscounts.register();
			SpellEquipmentRequirements.register();
		}
	}
}
