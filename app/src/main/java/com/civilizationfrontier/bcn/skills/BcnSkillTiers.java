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

	public static int presenceTier(Player player) {
		return tier(player, "guardian", "presence_lv");
	}

	public static int auraTier(Player player) {
		return tier(player, "assassin", "aura_lv");
	}

	public static int breathTier(Player player) {
		return tier(player, "paladin", "breath_lv");
	}

	public static int vitalEyeTier(Player player) {
		return tier(player, "assassin", "eye_lv");
	}

	public static int greatshieldTier(Player player) {
		return tier(player, "guardian", "shield_lv");
	}

	public static int measureTier(Player player) {
		return tier(player, "assassin", "measure_lv");
	}

	public static int holyBarrierTier(Player player) {
		return tier(player, "paladin", "barrier_lv");
	}

	public static int faithResilienceTier(Player player) {
		return tier(player, "paladin", "faith_lv");
	}

	/** Highest unlocked index of baseId + 1..5 in category cfb:{category}. */
	public static int tier(Player player, String category, String baseId) {
		Integer debug = DEBUG_TIERS.get(player.getUUID() + "/" + category + "/" + baseId);
		if (debug != null) {
			return debug;
		}
		if (PUFFISH && player instanceof ServerPlayer serverPlayer) {
			return PuffishSkillTiers.tier(serverPlayer, category, baseId);
		}
		return 0;
	}

	/**
	 * cfb datapack が無い検証環境向けの Tier 上書き(/bcn_tier から設定).
	 * key は "{uuid}/{category}/{baseId}".
	 */
	private static final java.util.Map<String, Integer> DEBUG_TIERS = new java.util.HashMap<>();

	public static void setDebugTier(Player player, String category, String baseId, int tier) {
		String key = player.getUUID() + "/" + category + "/" + baseId;
		if (tier < 0) {
			DEBUG_TIERS.remove(key);
		} else {
			DEBUG_TIERS.put(key, tier);
		}
	}
}
