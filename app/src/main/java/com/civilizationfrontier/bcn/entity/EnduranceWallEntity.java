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
	private net.minecraft.core.Direction facing = net.minecraft.core.Direction.NORTH;

	public EnduranceWallEntity(EntityType<? extends Mob> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public void setFacingDirection(net.minecraft.core.Direction direction) {
		this.facing = direction;
	}

	@Override
	public void setPos(double x, double y, double z) {
		super.setPos(x, y, z);
		// 幅3x奥行1x高さ5の当たり判定(向きで回転). setPos 内部で
		// 型サイズの箱に再計算されるため、ここでカスタム箱を再適用する.
		net.minecraft.core.Direction f = facing == null ? net.minecraft.core.Direction.NORTH : facing;
		boolean northSouth = f.getAxis() == net.minecraft.core.Direction.Axis.Z;
		double halfW = northSouth ? 2.5 : 0.5;
		double halfD = northSouth ? 0.5 : 2.5;
		this.setBoundingBox(new net.minecraft.world.phys.AABB(
				x - halfW, y, z - halfD, x + halfW, y + 3.0, z + halfD));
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
