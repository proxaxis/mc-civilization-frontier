package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.mixin.FoodDataAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.SpellEngineMod;
import net.spell_engine.api.spell.event.SpellEvents;

/**
 * Mana Circulation (circulation_lv1-5): refunds 5% per tier of the exhaustion
 * charged by Spell Engine's cost.exhaust. The COST_CONSUME event fires
 * synchronously right after Player#causeFoodExhaustion, before FoodData#tick
 * drains the pool, so subtracting the discounted share restores it exactly.
 */
final class SpellCostDiscounts {
	private SpellCostDiscounts() {
	}

	static void register() {
		SpellEvents.COST_CONSUME.register(args -> {
			if (!(args.caster() instanceof ServerPlayer player)) {
				return;
			}
			int tier = BcnSkillTiers.circulationTier(player);
			if (tier <= 0) {
				return;
			}
			float exhaust = args.spell().value().cost.exhaust
					* SpellEngineMod.config.spell_cost_exhaust_multiplier;
			float refund = exhaust * 0.05f * tier;
			FoodDataAccessor data = (FoodDataAccessor) player.getFoodData();
			data.bcn$setExhaustion(Math.max(0.0f, data.bcn$getExhaustion() - refund));
		});
	}
}
