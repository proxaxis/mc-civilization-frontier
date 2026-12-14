package com.civilizationfrontier.bcn.lp;

import com.civilizationfrontier.bcn.Bcn;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * task-227 用 BlockEntityType 登録.
 * MachineBlockEntities は編集不可のため、追加パイプ/装置の型はここで登録する.
 * {@link BcnLpExtras#init()} からブロック登録後に呼ぶこと.
 */
public final class BcnLpExtraEntities {

	public static BlockEntityType<LpExtraPipeBlockEntity> LP_EXTRA_PIPE;
	public static BlockEntityType<LpLiquidPipeBlockEntity> LP_LIQUID_PIPE;
	public static BlockEntityType<LpPowerJunctionBlockEntity> LP_POWER_JUNCTION;
	public static BlockEntityType<LpTableBlockEntity> LP_TABLE;
	public static BlockEntityType<LpSecurityStationBlockEntity> LP_SECURITY_STATION;

	private BcnLpExtraEntities() {
	}

	private static <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityType<T> register(
			String name, BlockEntityType<T> type) {
		ResourceKey<BlockEntityType<?>> key = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Bcn.id(name));
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, type);
	}

	public static void init() {
		LP_EXTRA_PIPE = register("lp_extra_pipe", FabricBlockEntityTypeBuilder
				.create(LpExtraPipeBlockEntity::new,
						BcnLpExtras.PIPE_SATELLITE, BcnLpExtras.PIPE_FIREWALL,
						BcnLpExtras.PIPE_ENTRANCE, BcnLpExtras.PIPE_DESTINATION,
						BcnLpExtras.PIPE_INV_CONNECTOR, BcnLpExtras.PIPE_UNROUTED)
				.build());
		LP_LIQUID_PIPE = register("lp_liquid_pipe", FabricBlockEntityTypeBuilder
				.create(LpLiquidPipeBlockEntity::new,
						BcnLpExtras.PIPE_LIQUID_BASIC, BcnLpExtras.PIPE_LIQUID_CONNECTOR,
						BcnLpExtras.PIPE_LIQUID_EXTRACTOR, BcnLpExtras.PIPE_LIQUID_INSERTION,
						BcnLpExtras.PIPE_LIQUID_PROVIDER, BcnLpExtras.PIPE_LIQUID_REQUEST,
						BcnLpExtras.PIPE_LIQUID_SATELLITE)
				.build());
		LP_POWER_JUNCTION = register("lp_power_junction", FabricBlockEntityTypeBuilder
				.create(LpPowerJunctionBlockEntity::new,
						BcnLpExtras.LOGISTICS_POWER_JUNCTION,
						BcnLpExtras.LOGISTICS_EU_POWER_PROVIDER,
						BcnLpExtras.LOGISTICS_RF_POWER_PROVIDER)
				.build());
		LP_TABLE = register("lp_table", FabricBlockEntityTypeBuilder
				.create(LpTableBlockEntity::new,
						BcnLpExtras.LOGISTICS_CRAFTING_TABLE,
						BcnLpExtras.LOGISTICS_FUZZY_CRAFTING_TABLE,
						BcnLpExtras.LOGISTICS_REQUEST_TABLE)
				.build());
		LP_SECURITY_STATION = register("lp_security_station", FabricBlockEntityTypeBuilder
				.create(LpSecurityStationBlockEntity::new,
						BcnLpExtras.LOGISTIC_SECURITY_STATION)
				.build());
	}
}
