package com.civilizationfrontier.bcn.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 忍耐の壁 - Wall of Endurance.
 * 耐久値を持つ障壁エンティティ. 3x2 ブロックの当たり判定で敵の移動を実際に塞ぎ、
 * 被弾で耐久(体力)が減少し、耐久0または寿命(10秒)で消滅する.
 */
public class EnduranceWallEntity extends Mob {
	public static final int LIFETIME_TICKS = 200;
	public static final float WALL_HEALTH = 60.0f;

	public EnduranceWallEntity(EntityType<? extends Mob> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createWallAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, WALL_HEALTH)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.MOVEMENT_SPEED, 0.0)
				.add(Attributes.ATTACK_DAMAGE, 0.0);
	}

	@Override
	public void tick() {
		super.tick();
		this.setDeltaMovement(Vec3.ZERO);
		if (!this.level().isClientSide() && this.tickCount >= LIFETIME_TICKS) {
			this.discard();
		}
	}

	@Override
	public boolean canBeCollidedWith(Entity entity) {
		return true;
	}

	@Override
	public boolean canCollideWith(Entity entity) {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void pushEntities() {
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.isInvulnerableTo(level, source)) {
			return false;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}
}
