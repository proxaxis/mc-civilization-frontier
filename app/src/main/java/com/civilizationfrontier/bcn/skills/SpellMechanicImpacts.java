package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.Bcn;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.api.spell.event.SpellHandlers;

/**
 * Spell Engine の CUSTOM impact ハンドラを登録する.
 * スペル JSON 側は "action": {"type": "CUSTOM", "custom": {"handler": "bcn:xxx"}}
 * で参照する.
 */
public final class SpellMechanicImpacts {
	private SpellMechanicImpacts() {
	}

	public static void register() {
		// 忍耐の壁 - Wall of Endurance: 術者の前方に壁エンティティを召喚.
		SpellHandlers.registerCustomImpact(Bcn.id("endurance_wall"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: endurance_wall");
					BcnSpecialMechanics.spawnEnduranceWall(caster);
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 影分身 - Shadow Clone: 術者の GameProfile を持つデコイを召喚.
		SpellHandlers.registerCustomImpact(Bcn.id("shadow_clone"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: shadow_clone");
					if (caster instanceof ServerPlayer player) {
						BcnSpecialMechanics.spawnShadowClone(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 覆い隠す盾 - Covering Shield: 術者に肩代わりフラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("covering_shield"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: covering_shield");
					if (caster instanceof ServerPlayer player && target == caster) {
						BcnCombatHooks.applyCoveringShield(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 苦痛の代償 - Martyr's Bond: 対象へ術者とのペアを記録.
		SpellHandlers.registerCustomImpact(Bcn.id("martyrs_bond"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: martyrs_bond");
					if (caster instanceof ServerPlayer player && target != caster
							&& target instanceof net.minecraft.world.entity.LivingEntity living) {
						BcnCombatHooks.applyMartyrBond(player, living);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 致命打 - Deathblow: 術者に次の近接攻撃確定クリティカルフラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("deathblow"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: deathblow");
					if (caster instanceof ServerPlayer player) {
						BcnCombatHooks.applyDeathblow(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 深淵の呼吸 - Abyssal Breath: 術者に次の近接攻撃 ×1.5 フラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("abyssal_breath"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: abyssal_breath");
					if (caster instanceof ServerPlayer player) {
						BcnCombatHooks.applyAbyssalBreath(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 守護光 - Ward of Light: 対象に次の被弾 1 回無効フラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("ward"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: ward");
					if (target instanceof net.minecraft.world.entity.LivingEntity living) {
						BcnCombatHooks.applyWard(living);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 残像 - Afterimage: 術者に被弾 30% 回避フラグを付与.
		SpellHandlers.registerCustomImpact(Bcn.id("afterimage"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: afterimage");
					if (caster instanceof ServerPlayer player) {
						BcnCombatHooks.applyAfterimage(player);
					}
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 盾突撃 - Shield Charge: ダッシュ経路の敵へ DMG+ノックバック+スタンを予約.
		SpellHandlers.registerCustomImpact(Bcn.id("shield_charge"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: shield_charge");
					BcnSpecialMechanics.shieldCharge(caster, power.nonCriticalValue());
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 雷鎖 - Chain Lightning: 命中体から未ヒット敵へ最大 5 体連鎖.
		SpellHandlers.registerCustomImpact(Bcn.id("chain_lightning"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: chain_lightning");
					BcnSpecialMechanics.chainLightning(caster, target,
							power.nonCriticalValue());
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 重力操作 - Gravity Well: 井戸エンティティ召喚+術者以外へ移動封じ.
		SpellHandlers.registerCustomImpact(Bcn.id("gravity_well"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: gravity_well");
					BcnSpecialMechanics.spawnGravityWell(caster);
					BcnSpecialMechanics.applyImmobilize(caster, target);
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 挑発の影 - Shadow Taunt: 対象 Mob のターゲットを攪乱.
		SpellHandlers.registerCustomImpact(Bcn.id("taunt"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: taunt");
					BcnSpecialMechanics.applyTaunt(caster, target);
					return new SpellHandlers.ImpactResult(true, false);
				});

		// 聖別 - Consecrate: 対象がアンデッドの場合のみ DoT を付与.
		SpellHandlers.registerCustomImpact(Bcn.id("consecrate"),
				(spell, power, caster, target, context) -> {
					System.out.println("[bcn] impact fired: consecrate");
					return new SpellHandlers.ImpactResult(
							BcnSpecialMechanics.applyConsecrate(target), false);
				});
	}
}
