package com.civilizationfrontier.bcn.item;

import net.minecraft.world.item.ItemStack;

/**
 * 内蔵 MJ を消費して動く電動ツールの基底 (task-223).
 * {@link MjBatteryItem} の MJ 保持パターンを継承し、
 * 作業コストとしての放電判定ヘルパだけを追加する.
 */
public class MjPoweredItem extends MjBatteryItem {

	public MjPoweredItem(int capacity, int rate, int barColor, Properties properties) {
		super(capacity, rate, true, barColor, properties);
	}

	/** 充電が cost 以上あれば消費して true. 不足なら何もせず false. */
	protected boolean drain(ItemStack stack, int cost) {
		return extract(stack, cost) == cost;
	}

	/** cost 分の充電があるか (消費はしない). */
	protected boolean hasCharge(ItemStack stack, int cost) {
		return stored(stack) >= cost;
	}
}
