package com.civilizationfrontier.bcn.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.server.level.ServerLevel;

/**
 * IC2 非電動防具の基底 (task-223). 防御力は
 * {@link net.minecraft.world.item.equipment.ArmorMaterial} + humanoidArmor
 * プロパティで付与される. 特殊効果を持つ部位はサブクラスで
 * {@link #inventoryTick} を実装する.
 */
public class Ic2ArmorItem extends Item {

	private final ArmorType armorType;

	public Ic2ArmorItem(ArmorType armorType, Properties properties) {
		super(properties);
		this.armorType = armorType;
	}

	public ArmorType armorType() {
		return armorType;
	}

	/** 対応スロットに装備中の tick か. */
	protected boolean wornInSlot(EquipmentSlot slot) {
		return slot == armorType.getSlot();
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (wornInSlot(slot) && entity instanceof LivingEntity living) {
			wornTick(stack, level, living);
		}
	}

	/** 装備スロット内での毎 tick 処理 (オーバーライド用). */
	protected void wornTick(ItemStack stack, ServerLevel level, LivingEntity wearer) {
	}
}
