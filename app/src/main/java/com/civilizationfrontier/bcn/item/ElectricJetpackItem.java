package com.civilizationfrontier.bcn.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

/**
 * 電動ジェットパック (task-223). MJ を消費して推力を得る
 * {@link JetpackItem} の充電版 (armor 値は持たない, CHEST 装着).
 * 飛行コストは 8 MJ/tick.
 */
public class ElectricJetpackItem extends MjArmorItem {

	private static final int COST_PER_TICK = 8;
	private static final float THRUST = 0.16F;
	private static final double MAX_RISE = 0.55;

	public ElectricJetpackItem(int capacity, int rate, Properties properties) {
		super(capacity, rate, 0xCCAA33, ArmorType.CHESTPLATE,
				properties.equippable(EquipmentSlot.CHEST));
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (slot != EquipmentSlot.CHEST || !(entity instanceof Player)) {
			return;
		}
		if (entity.onGround() || entity.getXRot() >= -20.0F) {
			return;
		}
		Vec3 vel = entity.getDeltaMovement();
		if (vel.y >= MAX_RISE) {
			return;
		}
		if (!drain(stack, COST_PER_TICK)) {
			return;
		}
		entity.setDeltaMovement(vel.x, vel.y + THRUST, vel.z);
		entity.resetFallDistance();
	}
}
