package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.mixin.FoodDataAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.SpellEngineMod;
import net.spell_engine.api.spell.event.SpellEvents;

/**
 * Exhaust-cost adjustments driven by the COST_CONSUME event, which fires
 * synchronously right after Player#causeFoodExhaustion, before FoodData#tick
 * drains the pool, so subtracting from the exhaustion accumulator restores
 * the charge exactly.
 *
 * - Mana Circulation (circulation_lv1-5): refunds 5% per tier.
 * - Spell Cache (bcn:spell_cache flag, 10s): refunds the full charge of the
 *   first cast made while the flag is active, then consumes the flag. The
 *   item cost of the same cast is zeroed earlier in Ammo.ammoForSpell by
 *   SpellAmmoMixin.
 */
final class SpellCostDiscounts {
	private SpellCostDiscounts() {
	}

	static void register() {
		SpellEvents.COST_CONSUME.register(args -> {
			if (!(args.caster() instanceof ServerPlayer player)) {
				return;
			}
			float exhaust = args.spell().value().cost.exhaust
					* SpellEngineMod.config.spell_cost_exhaust_multiplier;
			float refund;
			String kind;
			if (player.hasEffect(BcnSpecialMechanics.SPELL_CACHE)) {
				player.removeEffect(BcnSpecialMechanics.SPELL_CACHE);
				refund = exhaust;
				kind = "spellCache";
			} else {
				int tier = BcnSkillTiers.circulationTier(player);
				if (tier <= 0) {
					return;
				}
				refund = exhaust * 0.05f * tier;
				kind = "circulation T" + tier;
			}
			FoodDataAccessor data = (FoodDataAccessor) player.getFoodData();
			data.bcn$setExhaustion(Math.max(0.0f, data.bcn$getExhaustion() - refund));
			System.out.println("[bcn] " + kind + " exhaust refund " + refund
					+ " " + player.getName().getString());
		});
	}
}
