package com.civilizationfrontier.bcn.entity;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * task-223 用: IC2 爆発物の遅延起爆スケジューラ.
 * 投擲 dynamite・設置 industrialtnt・nuke は独自 EntityType を持たない
 * (クライアント renderer 登録を避けるため) 代わりに
 * 爆発予約をサーバーティックで消化する設計とした.
 * 投擲物の軌道は発射時にアイテム側で即座に計算し、着弾点への
 * 爆発予約だけがここへ届く.
 */
public final class BcnIc2GearEntities {

	private record PendingBlast(ResourceKey<Level> dim, BlockPos pos, float power, int fuse,
			boolean fire, boolean nuclear) {
	}

	private static final List<PendingBlast> PENDING = new ArrayList<>();

	private BcnIc2GearEntities() {
	}

	/**
	 * 爆発を予約する. fuseTicks 後に pos で爆発する.
	 * nuclear=true は nuke 用で、爆発後に放射線風の効果 (毒・衰弱) と
	 * 大量の煙・炎パーティクルを周囲にばらまく.
	 */
	public static void scheduleBlast(ServerLevel level, BlockPos pos, float power, int fuseTicks,
			boolean fire, boolean nuclear) {
		PENDING.add(new PendingBlast(level.dimension(), pos.immutable(), power,
				Math.max(0, fuseTicks), fire, nuclear));
	}

	private static void tick(net.minecraft.server.MinecraftServer server) {
		if (PENDING.isEmpty()) {
			return;
		}
		for (int i = PENDING.size() - 1; i >= 0; i--) {
			PendingBlast blast = PENDING.get(i);
			ServerLevel level = server.getLevel(blast.dim());
			if (level == null) {
				PENDING.remove(i);
				continue;
			}
			int fuse = blast.fuse() - 1;
			if (fuse >= 0) {
				PENDING.set(i, new PendingBlast(blast.dim(), blast.pos(), blast.power(), fuse,
						blast.fire(), blast.nuclear()));
				continue;
			}
			PENDING.remove(i);
			BlastUtil.detonate(level, blast.pos(), blast.power(), blast.fire(), blast.nuclear());
		}
	}

	/** 爆発の実処理 (予約消化からのみ呼ばれる). */
	private static final class BlastUtil {

		static void detonate(ServerLevel level, BlockPos pos, float power, boolean fire,
				boolean nuclear) {
			level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
					power, fire, Level.ExplosionInteraction.TNT);
			if (!nuclear) {
				return;
			}
			double radius = power * 1.5;
			AABB box = new AABB(pos).inflate(radius);
			for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, box)) {
				victim.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 1));
				victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1));
			}
			level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 2.0,
					pos.getZ() + 0.5, 60, 3.0, 2.0, 3.0, 0.0);
			level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 3.0,
					pos.getZ() + 0.5, 120, 4.0, 3.0, 4.0, 0.02);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5,
					pos.getY() + 4.0, pos.getZ() + 0.5, 160, 5.0, 4.0, 5.0, 0.01);
		}
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(BcnIc2GearEntities::tick);
	}
}
