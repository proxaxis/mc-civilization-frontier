package com.civilizationfrontier.bcn.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

/**
 * スタティックブーツ (task-223). 歩行時の静電気で発電し、
 * 胸スロットの充電池装備へ 1 MJ/s 程度を充電する簡易版.
 */
public class StaticBootsItem extends Ic2ArmorItem {

	private static final int GENERATE_PER_SECOND = 1;

	public StaticBootsItem(Properties properties) {
		super(ArmorType.BOOTS, properties);
	}

	@Override
	protected void wornTick(ItemStack stack, ServerLevel level, LivingEntity wearer) {
		if (level.getGameTime() % 20 != 0) {
			return;
		}
		Vec3 vel = wearer.getDeltaMovement();
		if (vel.x * vel.x + vel.z * vel.z < 1.0e-4) {
			return; // 移動していなければ発電しない
		}
		ItemStack chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
		if (chest.getItem() instanceof MjBatteryItem battery) {
			battery.insert(chest, GENERATE_PER_SECOND * 20);
		}
	}
}
