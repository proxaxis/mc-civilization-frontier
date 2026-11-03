package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.entity.BcnEntities;
import com.civilizationfrontier.bcn.entity.EnduranceWallEntity;
import com.civilizationfrontier.bcn.entity.GravityWellEntity;
import com.civilizationfrontier.bcn.entity.ShadowCloneEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Spell Engine の impact だけでは表現できない特殊機構.
 *
 * A. 不屈の誓い: bcn:indomitability フラグを持つプレイヤーの致死を ALLOW_DEATH
 *    でキャンセルし、HP1 確保 + トーテム演出(entity event 35)+ Resistance/火炎耐性
 *    バフを付与してフラグを消費する.
 * B. 魂の安寧: bcn:soul_repose フラグを持つプレイヤーの死亡座標とインベントリを
 *    ALLOW_DEATH(ドロップ前)で記録し、AFTER_DEATH でその tick に生成された
 *    ドロップ品を特定、AFTER_RESPAWN でドロップ削除 + 死亡座標 TP + 復元する.
 * C. 忍耐の壁: スペル impact "bcn:endurance_wall" が術者前方に
 *    EnduranceWallEntity を召喚する.
 * D. 影分身: スペル impact "bcn:shadow_clone" が ShadowCloneEntity を召喚し、
 *    術者へ bcn:shadow_clone フラグを付与する. フラグ保有中の被弾は半減され、
 *    残り半分が分身へ転送される.
 * E. 術式保存: bcn:spell_cache フラグ(10s)保有中の最初のスペルキャストで、
 *    cost.item を SpellAmmoMixin(Ammo.ammoForSpell)が免除し、exhaust は
 *    SpellCostDiscounts が全額還元してフラグを消費する.
 * F. 盾突撃: スペル impact "bcn:shield_charge" がダッシュを予約し、着弾 tick に
 *    発進点→着地点の線分 2m 内の敵へ DMG+ノックバック+spell_engine:stun 3s を適用.
 * G. 雷鎖: スペル impact "bcn:chain_lightning" が命中体から 5m 内の未ヒット敵を
 *    順にたどり、最大 5 体へ DMG+visual-only 稲妻を落とす.
 * H. 重力操作: スペル impact "bcn:gravity_well" が GravityWellEntity を召喚し、
 *    術者以外の対象へ spell_engine:immobilize を付与する.
 * I. 挑発の影: スペル impact "bcn:taunt" が対象 Mob のターゲットを 6 秒間攪乱する
 *    (近くの別 Mob へのリターゲット、いなければ null).
 * J. 聖別: スペル impact "bcn:consecrate" が対象がアンデッドの場合のみ
 *    bcn:consecrate DoT(毎秒マジックダメージ, 8 秒)を付与する.
 */
public final class BcnSpecialMechanics {

	private static final Logger LOGGER = LoggerFactory.getLogger("bcn");
	/** バニラの不死のトーテム entity event(パーティクル+サウンド). */
	private static final byte TOTEM_EVENT = 35;
	/** 死亡地点ドロップ品の特定に使う半径. */
	private static final double DROP_SCAN_RADIUS = 8.0;
	/** 分身を探す半径. */
	private static final double CLONE_SEARCH_RADIUS = 32.0;
	/** 盾突撃の判定を解決するまでの tick 数(ダッシュの移動時間). */
	private static final int CHARGE_RESOLVE_TICKS = 10;
	/** 盾突撃が届く、ダッシュ経路線分からの距離(m). */
	private static final double CHARGE_HIT_RADIUS = 2.0;
	/** 雷鎖の連鎖半径(m). */
	private static final double CHAIN_RANGE = 8.0;
	/** 雷鎖の最大ヒット数(初撃を含む). */
	private static final int CHAIN_MAX_TARGETS = 5;
	/** 重力井戸を術者の前方へ置く距離(m). */
	private static final double WELL_FORWARD = 4.0;
	/** 重力井戸で付与する移動封じの持続(tick). */
	private static final int WELL_IMMOBILIZE_TICKS = 120;
	/** 挑発の攪乱時間(tick). */
	private static final int TAUNT_TICKS = 120;
	/** 挑発のリターゲット先を探す半径(m). */
	private static final double TAUNT_DECOY_RADIUS = 8.0;
	/** 聖別 DoT の持続(tick). */
	private static final int CONSECRATE_TICKS = 160;

	public static Holder<MobEffect> INDOMITABILITY;
	public static Holder<MobEffect> SOUL_REPOSE;
	public static Holder<MobEffect> SHADOW_CLONE;
	public static Holder<MobEffect> SPELL_CACHE;
	public static Holder<MobEffect> CONSECRATE;

	/** 死亡確定待ちの安寧スナップショット(ALLOW_DEATH 時点). */
	private static final Map<UUID, ReposeRecord> PENDING_REPOSE = new HashMap<>();
	/** 死亡確定済みの安寧レコード(AFTER_RESPAWN で消費). */
	private static final Map<UUID, ReposeRecord> CONFIRMED_REPOSE = new HashMap<>();
	/** 盾突撃の解決待ち(発動時に記録、着弾 tick に判定). */
	private static final List<PendingCharge> PENDING_CHARGES = new ArrayList<>();
	/** 挑発で攪乱中の Mob. */
	private static final Map<UUID, TauntRecord> TAUNTED = new HashMap<>();
	/** 重力井戸の重複召喚抑止(AREA impact は対象ごとに呼ばれるため tick 単位で抑止). */
	private static final Map<UUID, Long> WELL_DEDUP = new HashMap<>();
	/** spell_engine の効果ホルダー(遅延解決、未導入時は null のまま). */
	private static Holder<MobEffect> stunEffect;
	private static Holder<MobEffect> immobilizeEffect;

	private BcnSpecialMechanics() {
	}

	public static void init() {
		INDOMITABILITY = registerEffect("indomitability", 0xd4a017);
		SOUL_REPOSE = registerEffect("soul_repose", 0x9fd8ff);
		SHADOW_CLONE = registerEffect("shadow_clone", 0x3d3d5c);
		SPELL_CACHE = registerEffect("spell_cache", 0x4fc3f7);
		CONSECRATE = registerConsecrate();

		ServerLivingEntityEvents.ALLOW_DEATH.register(BcnSpecialMechanics::onAllowDeath);
		ServerLivingEntityEvents.AFTER_DEATH.register(BcnSpecialMechanics::onAfterDeath);
		ServerLivingEntityEvents.AFTER_DAMAGE.register(BcnSpecialMechanics::onAfterDamage);
		ServerPlayerEvents.AFTER_RESPAWN.register(BcnSpecialMechanics::onAfterRespawn);
		ServerTickEvents.END_SERVER_TICK.register(BcnSpecialMechanics::onServerTick);

		if (FabricLoader.getInstance().isModLoaded("spell_engine")) {
			SpellMechanicImpacts.register();
		}
	}

	private static Holder<MobEffect> registerEffect(String name, int color) {
		Registry.register(BuiltInRegistries.MOB_EFFECT, Bcn.id(name),
				new MobEffect(MobEffectCategory.BENEFICIAL, color) {
				});
		return BuiltInRegistries.MOB_EFFECT.get(Bcn.id(name)).orElseThrow();
	}

	/** 聖別の DoT 効果. 毎秒マジックダメージを与える有害効果. */
	private static Holder<MobEffect> registerConsecrate() {
		Registry.register(BuiltInRegistries.MOB_EFFECT, Bcn.id("consecrate"),
				new MobEffect(MobEffectCategory.HARMFUL, 0xf0d890) {
					@Override
					public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
						return duration % 20 == 0;
					}

					@Override
					public boolean applyEffectTick(ServerLevel level, LivingEntity entity,
							int amplifier) {
						entity.hurtServer(level, level.damageSources().magic(),
								2.0f + amplifier);
						return true;
					}
				});
		return BuiltInRegistries.MOB_EFFECT.get(Bcn.id("consecrate")).orElseThrow();
	}

	/** spell_engine の効果ホルダーを遅延解決する(未導入時は null). */
	private static Holder<MobEffect> spellEngineEffect(String name) {
		return BuiltInRegistries.MOB_EFFECT
				.get(Identifier.fromNamespaceAndPath("spell_engine", name))
				.map(holder -> (Holder<MobEffect>) holder)
				.orElse(null);
	}

	private static Holder<MobEffect> stunEffect() {
		if (stunEffect == null) {
			stunEffect = spellEngineEffect("stun");
		}
		return stunEffect;
	}

	private static Holder<MobEffect> immobilizeEffect() {
		if (immobilizeEffect == null) {
			immobilizeEffect = spellEngineEffect("immobilize");
		}
		return immobilizeEffect;
	}

	// ---- A. 不屈の誓い / B. 魂の安寧スナップショット ----

	private static boolean onAllowDeath(net.minecraft.world.entity.LivingEntity entity,
			net.minecraft.world.damagesource.DamageSource source, float amount) {
		if (!(entity instanceof ServerPlayer player)) {
			return true;
		}
		if (player.hasEffect(SOUL_REPOSE)) {
			PENDING_REPOSE.put(player.getUUID(), ReposeRecord.snapshot(player));
		}
		if (player.hasEffect(INDOMITABILITY)) {
			player.setHealth(1.0f);
			player.removeEffect(INDOMITABILITY);
			player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
			player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
			player.level().broadcastEntityEvent(player, TOTEM_EVENT);
			System.out.println("[bcn] indomitability saved " + player.getName().getString());
			return false;
		}
		return true;
	}

	// ---- B. 死亡確定時のドロップ品特定 ----

	private static void onAfterDeath(net.minecraft.world.entity.LivingEntity entity,
			net.minecraft.world.damagesource.DamageSource source) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}
		ReposeRecord record = PENDING_REPOSE.remove(player.getUUID());
		if (record == null) {
			return;
		}
		// die() 完了直後なので、この tick に死亡地点へ出た ItemEntity を UUID で特定する.
		AABB box = player.getBoundingBox().inflate(DROP_SCAN_RADIUS);
		for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, box,
				it -> it.getAge() == 0)) {
			record.dropIds.add(item.getUUID());
		}
		CONFIRMED_REPOSE.put(player.getUUID(), record);
	}

	// ---- B. リスポーン時のドロップ削除 + TP + インベントリ復元 ----

	private static void onAfterRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
		ReposeRecord record = CONFIRMED_REPOSE.remove(newPlayer.getUUID());
		if (record == null || alive) {
			return;
		}
		ServerLevel level = record.dimension != null
				? newPlayer.level().getServer().getLevel(record.dimension)
				: newPlayer.level();
		if (level == null) {
			return;
		}
		for (UUID id : record.dropIds) {
			Entity drop = level.getEntity(id);
			if (drop instanceof ItemEntity) {
				drop.discard();
			}
		}
		newPlayer.teleportTo(level, record.x, record.y, record.z,
				java.util.Set.of(), record.yaw, record.pitch, false);
		Inventory inv = newPlayer.getInventory();
		for (int i = 0; i < record.stacks.length && i < inv.getContainerSize(); i++) {
			inv.setItem(i, record.stacks[i].copy());
		}
		System.out.println("[bcn] soulRepose restored " + newPlayer.getName().getString()
				+ " at " + record.dimension);
	}

	// ---- D. 影分身のダメージ分散 ----

	private static void onAfterDamage(net.minecraft.world.entity.LivingEntity entity,
			net.minecraft.world.damagesource.DamageSource source, float baseDamage,
			float damageTaken, boolean blocked) {
		if (!(entity instanceof ServerPlayer player) || damageTaken <= 0.0f
				|| !player.hasEffect(SHADOW_CLONE)) {
			return;
		}
		AABB box = player.getBoundingBox().inflate(CLONE_SEARCH_RADIUS);
		for (ShadowCloneEntity clone : player.level().getEntitiesOfClass(
				ShadowCloneEntity.class, box, ShadowCloneEntity::canShareDamage)) {
			if (!player.getUUID().equals(clone.getOwnerUuid())) {
				continue;
			}
			float shared = damageTaken * ShadowCloneEntity.DAMAGE_SHARE;
			player.heal(shared);
			if (player.level() instanceof ServerLevel level) {
				clone.hurtServer(level, player.damageSources().generic(), shared);
			}
			System.out.println("[bcn] cloneShare " + shared + " "
					+ player.getName().getString());
			return;
		}
	}

	// ---- B. スナップショット ----

	private static final class ReposeRecord {
		ResourceKey<Level> dimension;
		double x;
		double y;
		double z;
		float yaw;
		float pitch;
		ItemStack[] stacks;
		List<UUID> dropIds = new ArrayList<>();

		static ReposeRecord snapshot(ServerPlayer player) {
			ReposeRecord r = new ReposeRecord();
			r.dimension = player.level().dimension();
			r.x = player.getX();
			r.y = player.getY();
			r.z = player.getZ();
			r.yaw = player.getYRot();
			r.pitch = player.getXRot();
			Inventory inv = player.getInventory();
			r.stacks = new ItemStack[inv.getContainerSize()];
			for (int i = 0; i < r.stacks.length; i++) {
				r.stacks[i] = inv.getItem(i).copy();
			}
			return r;
		}
	}

	// ---- C/D. スペル impact 側から呼ばれる生成系 ----

	/** 術者の正面へ壁エンティティを召喚する(spell impact または /summon 補助). */
	public static EnduranceWallEntity spawnEnduranceWall(net.minecraft.world.entity.LivingEntity caster) {
		if (caster == null || !(caster.level() instanceof ServerLevel level)) {
			return null;
		}
		Direction facing = Direction.fromYRot(caster.getYRot());
		BlockPos pos = caster.blockPosition().relative(facing, 2);
		EnduranceWallEntity wall = new EnduranceWallEntity(BcnEntities.ENDURANCE_WALL, level);
		wall.setFacingDirection(facing);
		wall.snapTo(pos.getX() + 0.5, caster.getY(), pos.getZ() + 0.5,
				facing.toYRot(), 0.0f);
		wall.setHealth(EnduranceWallEntity.WALL_HEALTH);
		level.addFreshEntity(wall);
		return wall;
	}

	/** 術者の分身デコイを召喚し、術者へ分身フラグを付与する. */
	public static ShadowCloneEntity spawnShadowClone(ServerPlayer caster) {
		ServerLevel level = caster.level();
		ShadowCloneEntity clone = new ShadowCloneEntity(BcnEntities.SHADOW_CLONE, level);
		Vec3 look = caster.getLookAngle().multiply(1, 0, 1).normalize().scale(0.5);
		clone.snapTo(caster.getX() + look.x, caster.getY(), caster.getZ() + look.z,
				caster.getYRot(), 0.0f);
		clone.setYBodyRot(caster.getYRot());
		clone.setYHeadRot(caster.getYRot());
		clone.setOwner(caster);
		clone.setHealth(ShadowCloneEntity.CLONE_HEALTH);
		level.addFreshEntity(clone);
		caster.addEffect(new MobEffectInstance(SHADOW_CLONE,
				ShadowCloneEntity.LIFETIME_TICKS, 0));
		return clone;
	}

	// ---- F. 盾突撃 ----

	/** ダッシュを予約する. 着弾 tick の判定は onServerTick が行う. */
	public static void shieldCharge(LivingEntity caster, double powerValue) {
		if (!(caster.level() instanceof ServerLevel level)) {
			return;
		}
		float damage = 4.0f + (float) Math.max(0.0, powerValue * 0.5);
		PENDING_CHARGES.add(new PendingCharge(caster.getUUID(), level.dimension(),
				caster.position(), level.getGameTime() + CHARGE_RESOLVE_TICKS, damage));
	}

	/** 発進点→着地点の線分 2m 内の敵へ DMG+ノックバック+スタンを適用する. */
	private static void resolveCharge(PendingCharge charge, ServerLevel level) {
		Entity entity = level.getEntity(charge.casterId);
		if (!(entity instanceof LivingEntity caster) || !caster.isAlive()) {
			return;
		}
		Vec3 start = charge.start;
		Vec3 end = caster.position();
		Vec3 axis = new Vec3(end.x - start.x, 0.0, end.z - start.z);
		if (axis.lengthSqr() < 1.0e-4) {
			axis = new Vec3(caster.getLookAngle().x, 0.0, caster.getLookAngle().z);
		}
		Vec3 pushDir = axis.normalize();
		AABB box = new AABB(start.x, start.y, start.z, end.x, end.y, end.z)
				.inflate(CHARGE_HIT_RADIUS + 0.5);
		Holder<MobEffect> stun = stunEffect();
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box,
				t -> t != caster && t.isAlive() && isHostile(t, caster))) {
			if (distanceToSegment(start, end, target.position()) > CHARGE_HIT_RADIUS) {
				continue;
			}
			target.hurtServer(level, level.damageSources().mobAttack(caster),
					charge.damage);
			target.push(pushDir.x * 0.9, 0.35, pushDir.z * 0.9);
			target.needsSync = true;
			if (stun != null) {
				target.addEffect(new MobEffectInstance(stun, 60, 0));
			}
		}
	}

	// ---- G. 雷鎖 ----

	/** 命中体から 5m 内の未ヒット敵へ順に連鎖し、最大 5 体へ DMG+稲妻演出を落とす. */
	public static void chainLightning(LivingEntity caster, Entity target,
			double powerValue) {
		if (!(target instanceof LivingEntity first)
				|| !(caster.level() instanceof ServerLevel level)) {
			LOGGER.info("[bcn] chainLightning: skipped target={}", target);
			return;
		}
		LOGGER.info("[bcn] chainLightning: fired on {}", first);
		float damage = (float) Math.max(2.0, powerValue);
		Set<UUID> hit = new HashSet<>();
		hit.add(first.getUUID());
		summonLightningVisual(level, first, caster);
		LivingEntity current = first;
		for (int i = hit.size(); i < CHAIN_MAX_TARGETS; i++) {
			LivingEntity next = nearestChainTarget(level, caster, current, hit);
			if (next == null) {
				break;
			}
			hit.add(next.getUUID());
			summonLightningVisual(level, next, caster);
			next.hurtServer(level,
					level.damageSources().indirectMagic(caster, caster), damage);
			current = next;
		}
	}

	/** 前段ヒット体から CHAIN_RANGE 内で最も近い未ヒットの敵を返す. */
	private static LivingEntity nearestChainTarget(ServerLevel level, LivingEntity caster,
			LivingEntity from, Set<UUID> hit) {
		LivingEntity best = null;
		double bestSqr = CHAIN_RANGE * CHAIN_RANGE;
		java.util.concurrent.atomic.AtomicInteger inBox = new java.util.concurrent.atomic.AtomicInteger();
		java.util.concurrent.atomic.AtomicInteger hostile = new java.util.concurrent.atomic.AtomicInteger();
		for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class,
				from.getBoundingBox().inflate(CHAIN_RANGE),
				e -> {
					inBox.incrementAndGet();
					boolean ok = e.isAlive() && e != caster && !hit.contains(e.getUUID())
							&& isHostile(e, caster);
					if (ok) hostile.incrementAndGet();
					return ok;
				})) {
			double distSqr = candidate.distanceToSqr(from);
			if (distSqr < bestSqr) {
				bestSqr = distSqr;
				best = candidate;
			}
		}
		LOGGER.info("[bcn] chainLightning: inBox={} hostileOk={} best={}",
				inBox.get(), hostile.get(), best);
		return best;
	}

	/** 演出のみの稲妻を対象位置へ召喚する(ダメージ・引火なし). */
	private static void summonLightningVisual(ServerLevel level, LivingEntity target,
			LivingEntity caster) {
		LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
		bolt.setVisualOnly(true);
		if (caster instanceof ServerPlayer player) {
			bolt.setCause(player);
		}
		bolt.snapTo(target.getX(), target.getY(), target.getZ());
		level.addFreshEntity(bolt);
	}

	// ---- H. 重力操作 ----

	/** 術者の前方へ重力井戸を召喚する. AREA impact の複数回呼出しを tick で抑止. */
	public static void spawnGravityWell(LivingEntity caster) {
		if (!(caster.level() instanceof ServerLevel level)) {
			return;
		}
		long now = level.getGameTime();
		if (WELL_DEDUP.getOrDefault(caster.getUUID(), -1L) == now) {
			return;
		}
		WELL_DEDUP.put(caster.getUUID(), now);
		Vec3 look = caster.getLookAngle();
		Vec3 flat = new Vec3(look.x, 0.0, look.z);
		Vec3 pos = flat.lengthSqr() > 1.0e-4
				? caster.position().add(flat.normalize().scale(WELL_FORWARD))
				: caster.position();
		GravityWellEntity well = new GravityWellEntity(BcnEntities.GRAVITY_WELL, level);
		well.snapTo(pos.x, pos.y + 0.5, pos.z, caster.getYRot(), 0.0f);
		level.addFreshEntity(well);
	}

	/** 術者以外の対象へ spell_engine:immobilize を付与する. */
	public static void applyImmobilize(LivingEntity caster, Entity target) {
		if (target == caster || !(target instanceof LivingEntity living)) {
			return;
		}
		Holder<MobEffect> immobilize = immobilizeEffect();
		if (immobilize != null) {
			living.addEffect(new MobEffectInstance(immobilize,
					WELL_IMMOBILIZE_TICKS, 0));
		}
	}

	// ---- I. 挑発の影 ----

	/** 対象 Mob のターゲットを 6 秒間攪乱する(別 Mob へのリターゲットまたは null). */
	public static void applyTaunt(LivingEntity caster, Entity target) {
		if (target == caster || !(target instanceof Mob mob)
				|| !(mob.level() instanceof ServerLevel level)) {
			return;
		}
		LivingEntity decoy = findTauntDecoy(mob, caster);
		TAUNTED.put(mob.getUUID(),
				new TauntRecord(mob, decoy, level.getGameTime() + TAUNT_TICKS));
		mob.setTarget(decoy);
	}

	/** 攪乱先: 対象の 8m 内で最も近い別の Mob(いなければ null でターゲット喪失). */
	private static LivingEntity findTauntDecoy(Mob mob, LivingEntity caster) {
		LivingEntity best = null;
		double bestSqr = TAUNT_DECOY_RADIUS * TAUNT_DECOY_RADIUS;
		for (Mob other : mob.level().getEntitiesOfClass(Mob.class,
				mob.getBoundingBox().inflate(TAUNT_DECOY_RADIUS),
				m -> m != mob && m != caster && m.isAlive())) {
			double distSqr = other.distanceToSqr(mob);
			if (distSqr < bestSqr) {
				bestSqr = distSqr;
				best = other;
			}
		}
		return best;
	}

	/** 攪乱中の Mob へ毎 tick ターゲットを強制する(AI の再取得を上書き). */
	private static void enforceTaunt(TauntRecord record, long gameTime) {
		Mob mob = record.mob;
		if (mob.isRemoved() || !mob.isAlive() || gameTime > record.expireAt) {
			return;
		}
		LivingEntity decoy = record.decoy;
		if (decoy != null && decoy.isAlive()) {
			if (mob.getTarget() != decoy) {
				mob.setTarget(decoy);
			}
		} else if (mob.getTarget() != null) {
			mob.setTarget(null);
		}
	}

	// ---- J. 聖別 ----

	/** 対象がアンデッドの場合のみ bcn:consecrate DoT(8 秒)を付与する. */
	public static boolean applyConsecrate(Entity target) {
		if (!(target instanceof LivingEntity living)
				|| !living.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)) {
			return false;
		}
		living.addEffect(new MobEffectInstance(CONSECRATE, CONSECRATE_TICKS, 0));
		return true;
	}

	// ---- F/I. サーバ tick 駆動 ----

	private static void onServerTick(MinecraftServer server) {
		if (!PENDING_CHARGES.isEmpty()) {
			for (int i = PENDING_CHARGES.size() - 1; i >= 0; i--) {
				PendingCharge charge = PENDING_CHARGES.get(i);
				ServerLevel level = server.getLevel(charge.dimension);
				if (level == null || level.getGameTime() >= charge.resolveTick) {
					PENDING_CHARGES.remove(i);
					if (level != null) {
						resolveCharge(charge, level);
					}
				}
			}
		}
		if (!TAUNTED.isEmpty()) {
			TAUNTED.values().removeIf(record -> record.mob.isRemoved()
					|| !record.mob.isAlive()
					|| record.mob.level().getGameTime() > record.expireAt);
			for (TauntRecord record : TAUNTED.values()) {
				enforceTaunt(record, record.mob.level().getGameTime());
			}
		}
	}

	/** 敵判定: 敵対モンスター、または戦闘中(ターゲット保持)の Mob. */
	private static boolean isHostile(LivingEntity entity, LivingEntity caster) {
		return entity instanceof Enemy
				|| (entity instanceof Mob mob && mob.getTarget() != null);
	}

	/** 点 P と線分 AB との最短距離. */
	private static double distanceToSegment(Vec3 a, Vec3 b, Vec3 p) {
		Vec3 ab = b.subtract(a);
		double lenSqr = ab.lengthSqr();
		if (lenSqr < 1.0e-8) {
			return p.distanceTo(a);
		}
		double t = Math.max(0.0, Math.min(1.0, p.subtract(a).dot(ab) / lenSqr));
		return p.distanceTo(a.add(ab.scale(t)));
	}

	private record PendingCharge(UUID casterId, ResourceKey<Level> dimension,
			Vec3 start, long resolveTick, float damage) {
	}

	private record TauntRecord(Mob mob, LivingEntity decoy, long expireAt) {
	}
}
