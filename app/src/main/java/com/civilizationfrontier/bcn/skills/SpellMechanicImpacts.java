package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.Bcn;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.api.spell.event.SpellHandlers;

/**
 * Spell Engine の CUSTOM impact ハンドラを登録する.
 * スペル JSON 側は "action": {"type": "CUSTOM", "custom": {"handler": "bcn:xxx"}}
 * で参照する.
 */
final class SpellMechanicImpacts {
	private SpellMechanicImpacts() {
	}

	static void register() {
		// 忍耐の壁 - Wall of Endurance: 術者の前方に壁エンティティを召喚.
		SpellHandlers.registerCustomImpact(Bcn.id("endurance_wall"),
				(spell, power, caster, target, context) -> {
					BcnSpecialMechanics.spawnEnduranceWall(caster);
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 影分身 - Shadow Clone: 術者の GameProfile を持つデコイを召喚.
		SpellHandlers.registerCustomImpact(Bcn.id("shadow_clone"),
				(spell, power, caster, target, context) -> {
					if (caster instanceof ServerPlayer player) {
						BcnSpecialMechanics.spawnShadowClone(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 覆い隠す盾 - Covering Shield: 術者に肩代わりフラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("covering_shield"),
				(spell, power, caster, target, context) -> {
					if (caster instanceof ServerPlayer player && target == caster) {
						BcnCombatHooks.applyCoveringShield(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 苦痛の代償 - Martyr's Bond: 対象へ術者とのペアを記録.
		SpellHandlers.registerCustomImpact(Bcn.id("martyrs_bond"),
				(spell, power, caster, target, context) -> {
					if (caster instanceof ServerPlayer player && target != caster
							&& target instanceof net.minecraft.world.entity.LivingEntity living) {
						BcnCombatHooks.applyMartyrBond(player, living);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 致命打 - Deathblow: 術者に次の近接攻撃確定クリティカルフラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("deathblow"),
				(spell, power, caster, target, context) -> {
					if (caster instanceof ServerPlayer player) {
						BcnCombatHooks.applyDeathblow(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});
	}
}
