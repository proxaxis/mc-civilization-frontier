package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.block.BcnPrDevices;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** task-226 用: Project:Red 装置群の BlockEntityType 登録 (MachineBlockEntities とは別管理). */
public final class BcnPrDeviceEntities {

	public static final BlockEntityType<PrTubeBlockEntity> PNEUMATIC_TUBE = register("pneumatic_tube",
			FabricBlockEntityTypeBuilder.create(PrTubeBlockEntity::new,
					BcnPrDevices.PNEUMATIC_TUBE, BcnPrDevices.RESTRICTION_TUBE,
					BcnPrDevices.TUBE_FRAME, BcnPrDevices.REDSTONE_TUBE_FRAME).build());
	public static final BlockEntityType<PrMachineBlockEntity> PR_MACHINE = register("pr_machine",
			FabricBlockEntityTypeBuilder.create(PrMachineBlockEntity::new,
					BcnPrDevices.BLOCK_BREAKER, BcnPrDevices.DEPLOYER, BcnPrDevices.EJECTOR,
					BcnPrDevices.FILTER, BcnPrDevices.IGNITER, BcnPrDevices.ITEM_DETECTOR,
					BcnPrDevices.TRANSPOSER, BcnPrDevices.BUFFER, BcnPrDevices.RELAY,
					BcnPrDevices.REGULATOR, BcnPrDevices.MANAGER, BcnPrDevices.SORTING_MACHINE,
					BcnPrDevices.SORTRON, BcnPrDevices.RETRIEVER).build());
	public static final BlockEntityType<PrConsumerBlockEntity> PR_BLULECTRIC = register("pr_blulectric",
			FabricBlockEntityTypeBuilder.create(PrConsumerBlockEntity::new,
					BcnPrDevices.BLULECTRIC_FURNACE, BcnPrDevices.CHARGING_BENCH).build());
	public static final BlockEntityType<PrTransformerBlockEntity> PR_TRANSFORMER = register(
			"pr_transformer",
			FabricBlockEntityTypeBuilder.create(PrTransformerBlockEntity::new,
					BcnPrDevices.BLULECTRIC_TRANSFORMER).build());
	public static final BlockEntityType<PrGeneratorBlockEntity> PR_GENERATOR = register("pr_generator",
			FabricBlockEntityTypeBuilder.create(PrGeneratorBlockEntity::new,
					BcnPrDevices.THERMOPILE, BcnPrDevices.KINETIC_GENERATOR).build());

	private BcnPrDeviceEntities() {
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType<T> type) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Bcn.id(name), type);
	}

	public static void init() {
	}
}
