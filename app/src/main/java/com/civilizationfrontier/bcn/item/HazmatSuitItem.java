package com.civilizationfrontier.bcn.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.server.level.ServerLevel;

/**
 * HAZMAT スーツ (task-223). 4 部位すべてを HazmatSuitItem で揃えると
 * 火炎耐性を持続付与する (火炎・溶岩耐性の簡易実装).
 */
public class HazmatSuitItem extends Ic2ArmorItem {

	public HazmatSuitItem(ArmorType armorType, Properties properties) {
		super(armorType, properties);
	}

	/** 4 部位とも HAZMAT 装備か. */
	public static boolean wearingFullSuit(LivingEntity entity) {
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
				EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			if (!(entity.getItemBySlot(slot).getItem() instanceof HazmatSuitItem)) {
				return false;
			}
		}
		return true;
	}

	@Override
	protected void wornTick(ItemStack stack, ServerLevel level, LivingEntity wearer) {
		if (armorType() != ArmorType.HELMET) {
			return; // 付与判定はヘルメット側で 1 回だけ行う
		}
		if (wearingFullSuit(wearer) && !wearer.hasEffect(MobEffects.FIRE_RESISTANCE)) {
			wearer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0,
					false, false, true));
		}
	}
}
