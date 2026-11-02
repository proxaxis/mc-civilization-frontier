package com.civilizationfrontier.bcn.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 重力操作 - Gravity Well.
 * 不可視の井戸エンティティ. 6 秒生存し、毎 tick 半径内の敵へ中心方向の
 * velocity を付与して吸い寄せる. REVERSE_PORTAL パーティクルで吸込みを演出する.
 */
public class GravityWellEntity extends Mob {
	public static final int LIFETIME_TICKS = 120;
	/** 吸い寄せが届く半径(m). スペルの AREA range と一致. */
	private static final double PULL_RADIUS = 6.0;
	/** 中心へ吸い込む力. tick ごとの velocity 増分. */
	private static final double PULL_STRENGTH = 0.12;
	/** これより近い敵はこれ以上引かない(中心への重なり防止). */
	private static final double CORE_DISTANCE = 0.8;

	public GravityWellEntity(EntityType<? extends Mob> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.setPersistenceRequired();
		this.setInvisible(true);
		this.setPermanentlyInvulnerable(true);
	}

	public static AttributeSupplier.Builder createWellAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.MOVEMENT_SPEED, 0.0)
				.add(Attributes.ATTACK_DAMAGE, 0.0);
	}

	@Override
	public void tick() {
		super.tick();
		this.setDeltaMovement(Vec3.ZERO);
		if (this.level().isClientSide()) {
			return;
		}
		ServerLevel level = (ServerLevel) this.level();
		if (this.tickCount >= LIFETIME_TICKS) {
			this.discard();
			return;
		}
		if (this.tickCount % 3 == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL,
					this.getX(), this.getY() + 0.5, this.getZ(),
					6, 0.6, 0.4, 0.6, 0.02);
		}
		Vec3 center = this.position();
		for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
				this.getBoundingBox().inflate(PULL_RADIUS),
				e -> e.isAlive() && e != this && isPullTarget(e))) {
			Vec3 delta = center.subtract(entity.position());
			double dist = delta.length();
			if (dist < CORE_DISTANCE || dist > PULL_RADIUS) {
				continue;
			}
			Vec3 pull = delta.normalize()
					.scale(PULL_STRENGTH * Math.min(dist / 2.0, 1.5));
			entity.addDeltaMovement(new Vec3(pull.x, pull.y * 0.3, pull.z));
			entity.needsSync = true;
		}
	}

	/** 吸い寄せ対象: 敵対モンスター、または戦闘中(ターゲット保持)の Mob. */
	private static boolean isPullTarget(LivingEntity entity) {
		return entity instanceof Enemy
				|| (entity instanceof Mob mob && mob.getTarget() != null);
	}

	@Override
	public boolean canBeCollidedWith(Entity entity) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean isPickable() {
		return false;
	}

	@Override
	protected void pushEntities() {
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}
}
