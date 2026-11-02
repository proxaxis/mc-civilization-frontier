package com.civilizationfrontier.bcn.skills;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 戦闘・回復イベントへのフック系機構.
 *
 * A. 近接クリティカル: PLAYER_ATTACK 由来の被弾 (LivingEntityMixin から呼ばれる
 *    applyMeleeCrit) で基礎 25% + 急所の目 Tier ×2% の確率判定を行い、
 *    成立時は 1.5 倍 + Player#crit 演出を行う. 致命打フラグ (bcn:deathblow)
 *    保有中は次の近接攻撃が確定クリティカルになる.
 * B. ダメージ肩代わり: AFTER_DAMAGE で実被弾の 50% を回復返しし、同量を
 *    術者へ転嫁する (術者の防御で再計算される). 覆い隠す盾は術者の背後半球に
 *    いる味方に適用、苦痛の代償はスペルで記録された対象に適用する.
 *    transferring フラグで転嫁由来のダメージの再転嫁を防止する.
 * C. 受回復増幅: heal() (LivingEntityMixin) で聖なる結界 Tier ×4% を増幅.
 * D. 状態異常耐性: addEffect() (LivingEntityMixin) で信仰の耐性 Tier ×5% を
 *    持続時間割引として適用し、即効系/超短時間効果は同確率でキャンセルする.
 */
public final class BcnCombatHooks {
	/** 基礎クリティカル率(パック共通). */
	private static final double CRIT_BASE_CHANCE = 0.25;
	/** 急所の目 1 Tier あたりの追加クリ率. */
	private static final double CRIT_CHANCE_PER_EYE_TIER = 0.02;
	/** クリティカル倍率(バニラ跳躍クリティカル相当). */
	private static final float CRIT_DAMAGE_MULT = 1.5f;
	/** 肩代わりの転嫁割合. */
	private static final float SHARE_RATIO = 0.5f;
	/** 覆い隠す盾が届く半径(スペルの AREA range と一致). */
	private static final double COVER_RADIUS = 6.0;
	/** 苦痛の代償が届く半径. */
	private static final double BOND_RADIUS = 16.0;
	/** 覆い隠す盾フラグの持続(スペル ↔️6 秒). */
	private static final int COVER_TICKS = 120;
	/** 苦痛の代償フラグ/記録の持続(スペル ↔️6 秒). */
	private static final int BOND_TICKS = 120;
	/** 致命打フラグの持続(次の近接攻撃まで待機). */
	private static final int DEATHBLOW_TICKS = 400;

	public static Holder<MobEffect> COVERING_SHIELD;
	public static Holder<MobEffect> MARTYRS_BOND;
	public static Holder<MobEffect> DEATHBLOW;

	/** 苦痛の代償: 対象 UUID → 術者と期限. */
	private static final Map<UUID, Bond> BONDS = new HashMap<>();
	/** 転嫁ダメージの再転嫁を防ぐ連鎖防止フラグ. */
	private static boolean transferring;

	private BcnCombatHooks() {
	}

	public static void init() {
		COVERING_SHIELD = registerEffect("covering_shield", 0x5f7f8f);
		MARTYRS_BOND = registerEffect("martyrs_bond", 0xb85f6e);
		DEATHBLOW = registerEffect("deathblow", 0xd8d8e8);

		ServerLivingEntityEvents.AFTER_DAMAGE.register(BcnCombatHooks::onAfterDamage);
	}

	private static Holder<MobEffect> registerEffect(String name, int color) {
		Registry.register(BuiltInRegistries.MOB_EFFECT,
				com.civilizationfrontier.bcn.Bcn.id(name),
				new MobEffect(MobEffectCategory.BENEFICIAL, color) {
				});
		return BuiltInRegistries.MOB_EFFECT
				.get(com.civilizationfrontier.bcn.Bcn.id(name)).orElseThrow();
	}

	// ---- A. 近接クリティカル (hurtServer の amount 書き換えから呼ばれる) ----

	public static float applyMeleeCrit(LivingEntity victim, DamageSource source, float amount) {
		if (amount <= 0.0f || !source.is(DamageTypes.PLAYER_ATTACK)
				|| !(source.getEntity() instanceof ServerPlayer attacker)) {
			return amount;
		}
		boolean forced = DEATHBLOW != null && attacker.hasEffect(DEATHBLOW);
		if (forced) {
			attacker.removeEffect(DEATHBLOW);
		}
		double chance = CRIT_BASE_CHANCE
				+ CRIT_CHANCE_PER_EYE_TIER * BcnSkillTiers.vitalEyeTier(attacker);
		if (!forced && attacker.getRandom().nextDouble() >= chance) {
			return amount;
		}
		attacker.crit(victim);
		victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(),
				SoundEvents.PLAYER_ATTACK_CRIT, attacker.getSoundSource(), 1.0f, 1.0f);
		return amount * CRIT_DAMAGE_MULT;
	}

	/** 致命打フラグを術者へ付与する(spell impact から呼ばれる). */
	public static void applyDeathblow(ServerPlayer caster) {
		caster.addEffect(new MobEffectInstance(DEATHBLOW, DEATHBLOW_TICKS, 0));
	}

	// ---- B. ダメージ肩代わり ----

	/** 覆い隠す盾フラグを術者へ付与する(spell impact から呼ばれる). */
	public static void applyCoveringShield(ServerPlayer caster) {
		caster.addEffect(new MobEffectInstance(COVERING_SHIELD, COVER_TICKS, 0));
	}

	/** 苦痛の代償: 対象へ術者とのペアを記録しフラグを付与する. */
	public static void applyMartyrBond(ServerPlayer caster, LivingEntity target) {
		if (caster == target || !(target.level() instanceof ServerLevel level)) {
			return;
		}
		BONDS.put(target.getUUID(),
				new Bond(caster.getUUID(), level.getGameTime() + BOND_TICKS));
		target.addEffect(new MobEffectInstance(MARTYRS_BOND, BOND_TICKS, 0));
	}

	private static void onAfterDamage(LivingEntity entity, DamageSource source,
			float baseDamage, float damageTaken, boolean blocked) {
		if (transferring || damageTaken <= 0.0f
				|| !(entity instanceof ServerPlayer victim)
				|| victim.isDeadOrDying()) {
			return;
		}
		ServerPlayer bearer = findCoverBearer(victim);
		if (bearer == null) {
			bearer = findBondBearer(victim);
		}
		if (bearer == null) {
			return;
		}
		float share = damageTaken * SHARE_RATIO;
		transferring = true;
		try {
			victim.heal(share);
			bearer.hurtServer(victim.level(), victim.damageSources().generic(), share);
		} finally {
			transferring = false;
		}
	}

	/** 覆い隠す盾: 術者の背後半球(水平視線の逆側)にいる味方のみ適用. */
	private static ServerPlayer findCoverBearer(ServerPlayer victim) {
		AABB box = victim.getBoundingBox().inflate(COVER_RADIUS);
		for (ServerPlayer candidate : victim.level()
				.getEntitiesOfClass(ServerPlayer.class, box)) {
			if (candidate == victim || !candidate.isAlive()
					|| COVERING_SHIELD == null
					|| !candidate.hasEffect(COVERING_SHIELD)) {
				continue;
			}
			double dx = victim.getX() - candidate.getX();
			double dz = victim.getZ() - candidate.getZ();
			if (dx * dx + dz * dz > COVER_RADIUS * COVER_RADIUS) {
				continue;
			}
			Vec3 look = candidate.getLookAngle();
			if (dx * look.x + dz * look.z < 0.0) {
				return candidate;
			}
		}
		return null;
	}

	/** 苦痛の代償: 記録済みペアの術者が範囲内に生存している場合のみ適用. */
	private static ServerPlayer findBondBearer(ServerPlayer victim) {
		if (MARTYRS_BOND == null || !victim.hasEffect(MARTYRS_BOND)) {
			return null;
		}
		Bond bond = BONDS.get(victim.getUUID());
		if (bond == null) {
			return null;
		}
		if (victim.level().getGameTime() > bond.expireAt) {
			BONDS.remove(victim.getUUID());
			return null;
		}
		ServerPlayer caster = victim.level().getServer().getPlayerList()
				.getPlayer(bond.caster);
		if (caster != null && caster.isAlive()
				&& caster.level() == victim.level()
				&& caster.distanceToSqr(victim) <= BOND_RADIUS * BOND_RADIUS) {
			return caster;
		}
		return null;
	}

	private static final class Bond {
		final UUID caster;
		final long expireAt;

		Bond(UUID caster, long expireAt) {
			this.caster = caster;
			this.expireAt = expireAt;
		}
	}

	// ---- C. 受回復増幅 (heal() の amount 書き換えから呼ばれる) ----

	public static float amplifyIncomingHeal(net.minecraft.world.entity.player.Player player,
			float amount) {
		if (amount <= 0.0f || !(player instanceof ServerPlayer serverPlayer)) {
			return amount;
		}
		int tier = BcnSkillTiers.holyBarrierTier(serverPlayer);
		return tier > 0 ? amount * (1.0f + 0.04f * tier) : amount;
	}

	// ---- D. 状態異常耐性 (addEffect() フックから呼ばれる) ----

	/** 確率キャンセル対象(即効系/残り 1  tick 以下)の有害効果なら真を返す. */
	public static boolean shouldCancelHarmfulEffect(LivingEntity entity,
			MobEffectInstance instance) {
		if (!(entity instanceof ServerPlayer player) || instance == null) {
			return false;
		}
		MobEffect effect = instance.getEffect().value();
		if (effect.getCategory() != MobEffectCategory.HARMFUL) {
			return false;
		}
		if (!effect.isInstantaneous() && instance.getDuration() > 1) {
			return false;
		}
		int tier = BcnSkillTiers.faithResilienceTier(player);
		return tier > 0 && player.getRandom().nextDouble() < 0.05 * tier;
	}

	/** 持続型の有害効果を Tier ×5% 割引した複製を返す(対象外はそのまま). */
	public static MobEffectInstance discountHarmfulEffect(LivingEntity entity,
			MobEffectInstance instance) {
		if (!(entity instanceof ServerPlayer player) || instance == null
				|| instance.isInfiniteDuration() || instance.getDuration() <= 1) {
			return instance;
		}
		MobEffect effect = instance.getEffect().value();
		if (effect.getCategory() != MobEffectCategory.HARMFUL
				|| effect.isInstantaneous()) {
			return instance;
		}
		int tier = BcnSkillTiers.faithResilienceTier(player);
		if (tier <= 0) {
			return instance;
		}
		float scale = 1.0f - 0.05f * tier;
		return instance.getDuration() * scale >= 1.0f
				? instance.withScaledDuration(scale)
				: instance;
	}
}
