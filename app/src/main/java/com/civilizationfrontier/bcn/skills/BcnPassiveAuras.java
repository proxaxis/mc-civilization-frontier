package com.civilizationfrontier.bcn.skills;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 常時発動パッシブオーラ.
 *
 * 清らかな息吹 (paladin breath_lv1-5):
 *   毎秒、保持者の周囲 8m にいるプレイヤー(保持者自身を含む)へ
 *   最大体力の 2% * tier だけ heal する.
 *   「自然回復 +X%/s」は対象自身の最大体力の X%/s を直接 heal する
 *   オーラと解釈した. 複数保持者のオーラが重なった場合は
 *   その対象に届く最大 tier のみ適用し、加算スタックしない.
 */
public final class BcnPassiveAuras {
	/** 清らかな息吹の効果半径(m). */
	private static final double PURE_BREATH_RADIUS = 8.0;
	/** 清らかな息吹の tier1 あたり秒間回復割合(最大体力比). */
	private static final double PURE_BREATH_FRACTION_PER_TIER = 0.02;
	/** 回復配布の間隔(tick). 20tick = 1 秒. */
	private static final int PURE_BREATH_INTERVAL = 20;

	private BcnPassiveAuras() {
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(BcnPassiveAuras::onEndTick);
	}

	private static void onEndTick(MinecraftServer server) {
		if (server.getTickCount() % PURE_BREATH_INTERVAL != 0) {
			return;
		}
		Map<ServerPlayer, Integer> healTiers = new HashMap<>();
		for (ServerPlayer holder : server.getPlayerList().getPlayers()) {
			int tier = BcnSkillTiers.breathTier(holder);
			if (tier <= 0 || !holder.isAlive() || holder.isSpectator()) {
				continue;
			}
			ServerLevel level = holder.level();
			double radiusSqr = PURE_BREATH_RADIUS * PURE_BREATH_RADIUS;
			for (ServerPlayer target : server.getPlayerList().getPlayers()) {
				if (target.level() != level || !target.isAlive() || target.isSpectator()
						|| target.distanceToSqr(holder) > radiusSqr
						|| target.getHealth() >= target.getMaxHealth()) {
					continue;
				}
				healTiers.merge(target, tier, Math::max);
			}
		}
		for (Map.Entry<ServerPlayer, Integer> entry : healTiers.entrySet()) {
			ServerPlayer target = entry.getKey();
			float amount = (float) (target.getMaxHealth()
					* PURE_BREATH_FRACTION_PER_TIER * entry.getValue());
			target.heal(amount);
			System.out.println("[bcn] breathAura heal " + amount + " "
					+ target.getName().getString());
		}
	}
}
