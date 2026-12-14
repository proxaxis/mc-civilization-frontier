package com.civilizationfrontier.bcn.worldgen;

import com.civilizationfrontier.bcn.Bcn;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * task-225 用: Project:Red 系の新規鉱石 worldgen 登録.
 * {@link BcnWorldgen} は共有ファイルのため、同型の addFeature パターンをこちらに分離する.
 */
public final class BcnPrWorldgen {

	private BcnPrWorldgen() {
	}

	public static void init() {
		addOverworldOres("green_sapphire_ore");
	}

	private static void addOverworldOres(String name) {
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
				placedFeature(name));
	}

	private static ResourceKey<PlacedFeature> placedFeature(String name) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Bcn.id(name));
	}
}
