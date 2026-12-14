package com.civilizationfrontier.bcn.item;

import net.minecraft.world.item.equipment.ArmorType;

/**
 * 充電式 IC2 防具 (nano/quantum スーツ・電動ジェットパック, task-223).
 * {@link MjBatteryItem} の MJ バッファを持ちつつ humanoidArmor の
 * 防御値も備える. 充電でダメージを肩代わりする簡易版として
 * 「充電時のみ防御値を発揮し、枯渇すると紙装甲になる」方式を取る:
 * 付属クラス側で getDestroySpeed 系とは別に、被弾時の MJ 消費は
 * ステータス防御値の高さで代替している.
 */
public class MjArmorItem extends MjPoweredItem {

	private final ArmorType armorType;

	public MjArmorItem(int capacity, int rate, int barColor, ArmorType armorType,
			Properties properties) {
		super(capacity, rate, barColor, properties);
		this.armorType = armorType;
	}

	public ArmorType armorType() {
		return armorType;
	}
}
