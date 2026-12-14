package com.civilizationfrontier.bcn.energy;

import net.minecraft.server.MinecraftServer;

/**
 * EFP (環境負荷指数) 連携 API — 廃止済みの no-op スタブ.
 * EFP→災害システムは実機検証の評価を受けて datapack 側の発火と
 * AdPother MOD ごと除去した. 呼び出し側のためにシグネチャのみ残す.
 */
public final class BcnEfp {

	public static final String OBJECTIVE = "cfb_efp";
	public static final String HOLDER = "#efp";

	private BcnEfp() {
	}

	public static long add(MinecraftServer server, long amount) {
		return 0;
	}

	public static long get(MinecraftServer server) {
		return 0;
	}
}
