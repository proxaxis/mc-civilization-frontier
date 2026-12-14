package com.civilizationfrontier.bcn.item;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.item.Item;

/**
 * アサメ (PR の athame). 銀の儀礼用ナイフ.
 * エンダーマンへの攻撃時のみ大幅な追加ダメージを与え、他の敵には素手並み.
 */
public class BcnAthameItem extends Item {

	private static final float ENDERMAN_BONUS = 16.0F;

	public BcnAthameItem(Properties properties) {
		super(properties);
	}

	@Override
	public float getAttackDamageBonus(Entity target, float base, DamageSource source) {
		return super.getAttackDamageBonus(target, base, source)
				+ (target instanceof Enderman ? ENDERMAN_BONUS : 0.0F);
	}
}
