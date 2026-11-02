package com.civilizationfrontier.bcn.entity;

import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 影分身 - Shadow Clone.
 * 術者の GameProfile スキンを持つ人型デコイ. 敵のターゲットを術者から引き受け、
 * 被弾を分散する(分散ロジックは BcnSpecialMechanics 側で術者の被弾を半減して
 * 本エンティティへ転送する). 8秒または術者の分身フラグ消滅で消える.
 */
@SuppressWarnings({ "unchecked", "rawtypes" })
public class ShadowCloneEntity extends Mannequin {
	public static final int LIFETIME_TICKS = 160;
	public static final float CLONE_HEALTH = 40.0f;
	/** 術者の被弾のうち分身へ転送する割合. */
	public static final float DAMAGE_SHARE = 0.5f;
	/** 挑発の吸収半径. */
	private static final double TAUNT_RADIUS = 16.0;

	private UUID ownerUuid;

	public ShadowCloneEntity(EntityType<? extends LivingEntity> type, Level level) {
		super((EntityType) type, level);
	}

	public static AttributeSupplier.Builder createCloneAttributes() {
		return LivingEntity.createLivingAttributes()
				.add(Attributes.MAX_HEALTH, CLONE_HEALTH)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
				.add(Attributes.MOVEMENT_SPEED, 0.0);
	}

	/** 術者を記録し、術者の GameProfile をマネキンプロフィールへ複写する. */
	public void setOwner(ServerPlayer owner) {
		this.ownerUuid = owner.getUUID();
		this.setComponent(DataComponents.PROFILE,
				ResolvableProfile.createResolved(owner.getGameProfile()));
		this.setCustomName(owner.getDisplayName());
	}

	public UUID getOwnerUuid() {
		return this.ownerUuid;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			return;
		}
		ServerLevel level = (ServerLevel) this.level();
		if (this.tickCount >= LIFETIME_TICKS) {
			this.discard();
			return;
		}
		if (this.tickCount % 10 != 0) {
			return;
		}
		ServerPlayer owner = this.ownerUuid == null
				? null
				: level.getServer().getPlayerList().getPlayer(this.ownerUuid);
		if (owner == null || owner.isRemoved()
				|| !owner.hasEffect(com.civilizationfrontier.bcn.skills.BcnSpecialMechanics.SHADOW_CLONE)) {
			this.discard();
			return;
		}
		AABB box = this.getBoundingBox().inflate(TAUNT_RADIUS);
		for (Mob mob : level.getEntitiesOfClass(Mob.class, box,
				m -> m.getTarget() == owner)) {
			mob.setTarget(this);
		}
	}

	/** 術者の被弾をこの分身へ分散する際の生存確認. */
	public boolean canShareDamage() {
		return this.isAlive() && this.ownerUuid != null;
	}
}
