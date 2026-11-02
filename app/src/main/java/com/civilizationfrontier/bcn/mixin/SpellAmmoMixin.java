package com.civilizationfrontier.bcn.mixin;

import com.civilizationfrontier.bcn.skills.BcnSpecialMechanics;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.cost.Ammo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Spell Cache: while the bcn:spell_cache flag effect is active, ammoForSpell
 * reports the spell's cost.item as satisfied with consume=0 — the same
 * Ammo.Result shape creative mode (instabuild) receives — so the next cast
 * neither requires nor consumes its item cost. The flag itself is consumed
 * by SpellCostDiscounts on the COST_CONSUME event.
 */
@Mixin(Ammo.class)
public abstract class SpellAmmoMixin {
	@Inject(method = "ammoForSpell", at = @At("HEAD"), cancellable = true)
	private static void bcn$spellCacheFreeAmmo(Player player, Spell spell, ItemStack weaponStack,
			CallbackInfoReturnable<Ammo.Result> cir) {
		if (!player.hasEffect(BcnSpecialMechanics.SPELL_CACHE)) {
			return;
		}
		Spell.Cost.Item item = spell.cost.item;
		if (item == null || item.id == null || item.id.isEmpty()) {
			return;
		}
		cir.setReturnValue(new Ammo.Result(true, Ammo.Searched.from(item.id), 0,
				List.<Ammo.Source>of()));
	}
}
