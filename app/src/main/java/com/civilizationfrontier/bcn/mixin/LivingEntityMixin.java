package com.civilizationfrontier.bcn.mixin;

import com.civilizationfrontier.bcn.skills.BcnHungerHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mana Shield: while bcn:mana_shield is active, 30% of incoming damage is
 * cancelled and paid for as food exhaustion instead. Starvation damage is
 * excluded so the shield cannot feed on its own cost.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float bcn$manaShield(float amount, ServerLevel level, DamageSource source, float originalAmount) {
		if ((Object) this instanceof ServerPlayer player
				&& BcnHungerHooks.MANA_SHIELD != null
				&& player.hasEffect(BcnHungerHooks.MANA_SHIELD)
				&& !source.is(DamageTypes.STARVE)
				&& amount > 0.0f) {
			float blocked = amount * BcnHungerHooks.MANA_SHIELD_ABSORB;
			player.causeFoodExhaustion(blocked * BcnHungerHooks.MANA_SHIELD_EXHAUST_PER_DAMAGE);
			return amount - blocked;
		}
		return amount;
	}
}
