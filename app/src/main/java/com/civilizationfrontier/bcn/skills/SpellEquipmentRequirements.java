package com.civilizationfrontier.bcn.skills;

import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellEvents;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_engine.internals.cost.Ammo;

/**
 * Equipment requirements for cfb spells (shield / dagger / mace / legendary weapon).
 * Spell Engine has no equipped-item requirement, only inventory costs, so a
 * CASTING_ATTEMPT veto is registered here. The required tag is reported back as
 * the "missing item" so the client shows what is needed.
 */
final class SpellEquipmentRequirements {
	private static final Map<Identifier, TagKey<Item>> REQUIRED = Map.of(
			Identifier.fromNamespaceAndPath("cfb", "guardian_bulwark"), tag("required_shield"),
			Identifier.fromNamespaceAndPath("cfb", "guardian_charge"), tag("required_shield"),
			Identifier.fromNamespaceAndPath("cfb", "guardian_seismic"), tag("required_mace"),
			Identifier.fromNamespaceAndPath("cfb", "assassin_shadow_strike"), tag("required_dagger"),
			Identifier.fromNamespaceAndPath("cfb", "assassin_deathblow"), tag("required_dagger"),
			Identifier.fromNamespaceAndPath("cfb", "assassin_burial"), tag("required_legendary_weapon"));

	private static final Map<String, String> TAG_LABELS = Map.of(
			"required_shield", "盾",
			"required_mace", "メイス",
			"required_dagger", "短剣",
			"required_legendary_weapon", "伝説の武器");

	private SpellEquipmentRequirements() {
	}

	private static TagKey<Item> tag(String name) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("cfb", name));
	}

	static void register() {
		SpellEvents.CASTING_ATTEMPT.POST.register(args -> {
			TagKey<Item> required = args.spell().unwrapKey()
					.map(key -> REQUIRED.get(key.identifier()))
					.orElse(null);
			if (required == null || hasEquipped(args.caster(), required)) {
				return null;
			}
			String spellName = args.spell().unwrapKey().map(key -> key.identifier().getPath()).orElse("?");
			String label = TAG_LABELS.getOrDefault(required.location().getPath(), required.location().getPath());
			if (args.caster() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
				serverPlayer.sendSystemMessage(Component.literal(
						"§c[" + spellName + "] 発動には " + label + " の装備が必要です"), true);
			}
			return SpellCast.Attempt.failMissingItem(
					new SpellCast.Attempt.MissingItemInfo(new Ammo.Searched(required, null)));
		});
	}

	private static boolean hasEquipped(Player player, TagKey<Item> tag) {
		return player.getMainHandItem().is(tag) || player.getOffhandItem().is(tag);
	}
}
