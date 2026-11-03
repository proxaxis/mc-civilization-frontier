package com.civilizationfrontier.bcn.mixin;

import com.civilizationfrontier.bcn.duck.BcnFoodDataAccess;

import com.civilizationfrontier.bcn.skills.BcnSkillTiers;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Deep Mana (mana_lv1-5): widens the saturation clamp in {@link FoodData#add}
 * from foodLevel to foodLevel * (1 + 0.06 * tier), so saturation can pool
 * beyond the food level as an outer reserve gauge.
 */
@Mixin(FoodData.class)
public abstract class FoodDataMixin implements BcnFoodDataAccess {
	@Unique
	private Player bcn$owner;

	@Override
	public Player bcn$getOwner() {
		return bcn$owner;
	}

	@Override
	public void bcn$setOwner(Player owner) {
		this.bcn$owner = owner;
	}

	@Redirect(method = "add", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
	private float bcn$widenSaturationCap(float value, float min, float max) {
		int tier = BcnSkillTiers.deepManaTier(bcn$owner);
		if (tier > 0) {
			float widened = max * (1.0f + 0.06f * tier);
			if (value > max) {
				System.out.println("[bcn] deepMana T" + tier + " cap " + max + " -> "
						+ widened + " " + (bcn$owner == null ? "?"
								: bcn$owner.getName().getString()));
			}
			max = widened;
		}
		return Mth.clamp(value, min, max);
	}
}
