package com.civilizationfrontier.bcn.mixin;

import com.civilizationfrontier.bcn.duck.BcnFoodDataAccess;

import com.civilizationfrontier.bcn.skills.BcnSkillTiers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wires the owning Player into its FoodData (for Deep Mana), and applies
 * Merciful Supply (mercy_lv1-5): -3% per tier to all exhaustion accumulation.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
	@Shadow
	protected FoodData foodData;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void bcn$attachFoodOwner(CallbackInfo ci) {
		((BcnFoodDataAccess) this.foodData).bcn$setOwner((Player) (Object) this);
	}

	@Unique
	private long bcn$mercyLogAt = -1000L;

	@ModifyArg(method = "causeFoodExhaustion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"))
	private float bcn$discountExhaustion(float exhaustion) {
		int tier = BcnSkillTiers.mercyTier((Player) (Object) this);
		if (tier > 0) {
			Player self = (Player) (Object) this;
			long now = self.level().getGameTime();
			if (now - bcn$mercyLogAt >= 100) {
				bcn$mercyLogAt = now;
				System.out.println("[bcn] mercy T" + tier + " exhaust discount "
						+ self.getName().getString());
			}
			return exhaustion * (1.0f - 0.03f * tier);
		}
		return exhaustion;
	}
}
