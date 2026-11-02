package com.civilizationfrontier.bcn.skills;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.puffish.skillsmod.api.Skill;
import net.puffish.skillsmod.api.SkillsAPI;

/**
 * Direct Pufferfish's Skills access. Only loaded when puffish_skills is present;
 * all callers must go through {@link BcnSkillTiers}.
 */
final class PuffishSkillTiers {
	private PuffishSkillTiers() {
	}

	/** Highest unlocked index of baseId + 1..5 in category cfb:{category}. */
	static int tier(ServerPlayer player, String category, String baseId) {
		try {
			var cat = SkillsAPI.getCategory(Identifier.fromNamespaceAndPath("cfb", category));
			if (cat.isEmpty()) {
				return 0;
			}
			int tier = 0;
			for (int i = 1; i <= 5; i++) {
				var skill = cat.get().getSkill(baseId + i);
				if (skill.isPresent() && skill.get().getState(player) == Skill.State.UNLOCKED) {
					tier = i;
				}
			}
			return tier;
		} catch (Throwable ignored) {
			return 0;
		}
	}
}
