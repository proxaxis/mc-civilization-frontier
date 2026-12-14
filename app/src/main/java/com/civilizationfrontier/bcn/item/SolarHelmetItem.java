package com.civilizationfrontier.bcn.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.server.level.ServerLevel;

/**
 * ソーラーヘルメット (task-223). 日中かつ空が見える場所で
 * 装着していると、胸スロットの充電池装備 (batpack/lappack/
 * 電動防具) へ 1 MJ/s 程度の発電を行う簡易版.
 */
public class SolarHelmetItem extends Ic2ArmorItem {

	private static final int GENERATE_PER_SECOND = 1;

	public SolarHelmetItem(Properties properties) {
		super(ArmorType.HELMET, properties);
	}

	@Override
	protected void wornTick(ItemStack stack, ServerLevel level, LivingEntity wearer) {
		if (level.getGameTime() % 20 != 0) {
			return;
		}
		BlockPos skyPos = wearer.blockPosition().above();
		if (!level.canSeeSky(skyPos)
				|| level.getBrightness(LightLayer.SKY, skyPos) < 12) {
			return;
		}
		ItemStack chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
		if (chest.getItem() instanceof MjBatteryItem battery) {
			battery.insert(chest, GENERATE_PER_SECOND * 20);
		}
	}
}
