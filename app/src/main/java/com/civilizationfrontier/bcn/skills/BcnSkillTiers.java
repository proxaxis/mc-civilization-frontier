package com.civilizationfrontier.bcn.skills;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Reads unlocked passive tiers from Pufferfish's Skills (cfb datapack categories).
 * Returns 0 when the mod/category/skill is absent or the player is not a ServerPlayer.
 * This class deliberately holds no puffish API references so it is safe to touch
 * from mixins on both sides; the actual lookup lives in {@link PuffishSkillTiers}.
 */
public final class BcnSkillTiers {
	private static final boolean PUFFISH = FabricLoader.getInstance().isModLoaded("puffish_skills");

	private BcnSkillTiers() {
	}

	public static int deepManaTier(Player player) {
		return tier(player, "mage", "mana_lv");
	}

	public static int circulationTier(Player player) {
		return tier(player, "mage", "circulation_lv");
	}

	public static int mercyTier(Player player) {
		return tier(player, "paladin", "mercy_lv");
	}

	/** Highest unlocked index of baseId + 1..5 in category cfb:{category}. */
	public static int tier(Player player, String category, String baseId) {
		if (PUFFISH && player instanceof ServerPlayer serverPlayer) {
			return PuffishSkillTiers.tier(serverPlayer, category, baseId);
		}
		return 0;
	}
}
