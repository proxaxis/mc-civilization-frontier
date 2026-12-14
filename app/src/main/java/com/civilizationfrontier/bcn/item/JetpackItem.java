package com.civilizationfrontier.bcn.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

/**
 * ジェットパック (燃料式, task-223). 胸スロット装備中に
 * 空中で上を向きながら落下し始めると推力がかかる簡易飛行.
 * (入力キー検知がクライアント側のため、代わりに「空中 + 上向き + 降下」
 * を上昇トリガとする) 燃料消費は簡易のため無し.
 * 上位の電動版は {@link ElectricJetpackItem} (MJ 消費・推力強化).
 */
public class JetpackItem extends Item {

	protected static final EquipmentSlot WORN_SLOT = EquipmentSlot.CHEST;

	private final float thrust;
	private final double maxRise;

	public JetpackItem(float thrust, double maxRise, Properties properties) {
		super(properties.equippable(WORN_SLOT).stacksTo(1));
		this.thrust = thrust;
		this.maxRise = maxRise;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (slot != WORN_SLOT || !(entity instanceof Player)) {
			return;
		}
		if (!canThrust(stack, entity)) {
			return;
		}
		Vec3 vel = entity.getDeltaMovement();
		if (vel.y < maxRise) {
			entity.setDeltaMovement(vel.x, vel.y + thrust, vel.z);
		}
		entity.resetFallDistance();
	}

	/** 推力をかける条件. 空中で上向きに視線を向け降下中のとき点火. */
	protected boolean canThrust(ItemStack stack, Entity entity) {
		return !entity.onGround() && entity.getXRot() < -20.0F
				&& entity.getDeltaMovement().y < maxRise;
	}
}
