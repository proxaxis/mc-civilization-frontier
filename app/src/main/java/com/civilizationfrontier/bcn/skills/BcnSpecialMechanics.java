package com.civilizationfrontier.bcn.skills;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.entity.BcnEntities;
import com.civilizationfrontier.bcn.entity.EnduranceWallEntity;
import com.civilizationfrontier.bcn.entity.ShadowCloneEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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
 */
public final class BcnSpecialMechanics {
	/** バニラの不死のトーテム entity event(パーティクル+サウンド). */
	private static final byte TOTEM_EVENT = 35;
	/** 死亡地点ドロップ品の特定に使う半径. */
	private static final double DROP_SCAN_RADIUS = 8.0;
	/** 分身を探す半径. */
	private static final double CLONE_SEARCH_RADIUS = 32.0;

	public static Holder<MobEffect> INDOMITABILITY;
	public static Holder<MobEffect> SOUL_REPOSE;
	public static Holder<MobEffect> SHADOW_CLONE;

	/** 死亡確定待ちの安寧スナップショット(ALLOW_DEATH 時点). */
	private static final Map<UUID, ReposeRecord> PENDING_REPOSE = new HashMap<>();
	/** 死亡確定済みの安寧レコード(AFTER_RESPAWN で消費). */
	private static final Map<UUID, ReposeRecord> CONFIRMED_REPOSE = new HashMap<>();

	private BcnSpecialMechanics() {
	}

	public static void init() {
		INDOMITABILITY = registerEffect("indomitability", 0xd4a017);
		SOUL_REPOSE = registerEffect("soul_repose", 0x9fd8ff);
		SHADOW_CLONE = registerEffect("shadow_clone", 0x3d3d5c);

		ServerLivingEntityEvents.ALLOW_DEATH.register(BcnSpecialMechanics::onAllowDeath);
		ServerLivingEntityEvents.AFTER_DEATH.register(BcnSpecialMechanics::onAfterDeath);
		ServerLivingEntityEvents.AFTER_DAMAGE.register(BcnSpecialMechanics::onAfterDamage);
		ServerPlayerEvents.AFTER_RESPAWN.register(BcnSpecialMechanics::onAfterRespawn);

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
		wall.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
				facing.toYRot(), 0.0f);
		wall.setHealth(EnduranceWallEntity.WALL_HEALTH);
		level.addFreshEntity(wall);
		return wall;
	}

	/** 術者の分身デコイを召喚し、術者へ分身フラグを付与する. */
	public static ShadowCloneEntity spawnShadowClone(ServerPlayer caster) {
		ServerLevel level = caster.level();
		ShadowCloneEntity clone = new ShadowCloneEntity(BcnEntities.SHADOW_CLONE, level);
		Vec3 pos = caster.position().add(caster.getLookAngle().scale(0.5));
		clone.snapTo(pos.x, pos.y, pos.z, caster.getYRot(), 0.0f);
		clone.setOwner(caster);
		clone.setHealth(ShadowCloneEntity.CLONE_HEALTH);
		level.addFreshEntity(clone);
		caster.addEffect(new MobEffectInstance(SHADOW_CLONE,
				ShadowCloneEntity.LIFETIME_TICKS, 0));
		return clone;
	}
}
