package com.civilizationfrontier.bcn.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.server.level.ServerLevel;

/**
 * ゴムブーツ (task-223). 落下ダメージ軽減の簡易実装として
 * 装備中は低速落下 (Slow Falling) を持続付与する.
 */
public class RubberBootsItem extends Ic2ArmorItem {

	public RubberBootsItem(Properties properties) {
		super(ArmorType.BOOTS, properties);
	}

	@Override
	protected void wornTick(ItemStack stack, ServerLevel level, LivingEntity wearer) {
		if (!wearer.hasEffect(MobEffects.SLOW_FALLING)) {
			wearer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0,
					false, false, true));
		}
	}
}
