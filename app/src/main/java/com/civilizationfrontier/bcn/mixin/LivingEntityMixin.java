package com.civilizationfrontier.bcn.mixin;

import com.civilizationfrontier.bcn.skills.BcnCombatHooks;
import com.civilizationfrontier.bcn.skills.BcnHungerHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mana Shield: while bcn:mana_shield is active, 30% of incoming damage is
 * cancelled and paid for as food exhaustion instead. Starvation damage is
 * excluded so the shield cannot feed on its own cost.
 *
 * Melee crit (BcnCombatHooks): PLAYER_ATTACK sources get the pack-wide random
 * crit roll (Vital Eye / Deathblow), the Abyssal Breath x1.5 next-hit flag and
 * the Assassin's Measure backstab bonus.
 *
 * Ward of Light / Afterimage: incoming hits are fully negated while the flag
 * effect lasts (ward: first hit only, afterimage: 30% dodge roll).
 *
 * Greatshield Mastery: damage taken while blocking is reduced by 6% x tier.
 *
 * Holy Barrier: heal() amounts are amplified for barrier_lv tier holders.
 *
 * Faith Resilience: harmful effect applications are duration-discounted, or
 * cancelled outright for instantaneous effects, for faith_lv tier holders.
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
			System.out.println("[bcn] manaShield blocked " + blocked + " "
					+ player.getName().getString());
			return amount - blocked;
		}
		return amount;
	}

	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void bcn$negateHit(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> cir) {
		if (BcnCombatHooks.shouldNegateIncoming((LivingEntity) (Object) this, amount)) {
			cir.setReturnValue(false);
		}
	}

	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float bcn$meleeCrit(float amount, ServerLevel level, DamageSource source, float originalAmount) {
		return BcnCombatHooks.applyMeleeCrit((LivingEntity) (Object) this, source, amount);
	}

	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float bcn$meleeBonus(float amount, ServerLevel level, DamageSource source, float originalAmount) {
		return BcnCombatHooks.applyOutgoingMeleeBonus((LivingEntity) (Object) this, source, amount);
	}

	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float bcn$guardShield(float amount, ServerLevel level, DamageSource source, float originalAmount) {
		return BcnCombatHooks.applyBlockingReduction((LivingEntity) (Object) this, amount);
	}

	@ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
	private float bcn$holyBarrierAmplify(float amount) {
		if ((Object) this instanceof Player player) {
			return BcnCombatHooks.amplifyIncomingHeal(player, amount);
		}
		return amount;
	}

	@Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
			at = @At("HEAD"), cancellable = true)
	private void bcn$faithResistInstant(MobEffectInstance instance, Entity source,
			CallbackInfoReturnable<Boolean> cir) {
		if (BcnCombatHooks.shouldCancelHarmfulEffect((LivingEntity) (Object) this, instance)) {
			cir.setReturnValue(false);
		}
	}

	@ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
			at = @At("HEAD"), argsOnly = true)
	private MobEffectInstance bcn$faithResistDuration(MobEffectInstance instance) {
		return BcnCombatHooks.discountHarmfulEffect((LivingEntity) (Object) this, instance);
	}
}
