package com.civilizationfrontier.bcn.block.entity;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.block.BcnIc2Machines;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** task-222 専用: IC2 機械系 BlockEntityType の登録 (MachineBlockEntities は共有なので別管理). */
public final class BcnIc2MachineEntities {

	public static final BlockEntityType<Ic2ProcessorBlockEntity> IC2_PROCESSOR = register("ic2_processor",
			FabricBlockEntityTypeBuilder.create(Ic2ProcessorBlockEntity::new,
					BcnIc2Machines.ELECTRIC_FURNACE, BcnIc2Machines.INDUCTION_FURNACE,
					BcnIc2Machines.ELECTROLYZER, BcnIc2Machines.MASS_FABRICATOR).build());
	public static final BlockEntityType<IronFurnaceBlockEntity> IRON_FURNACE = register("iron_furnace",
			FabricBlockEntityTypeBuilder.create(IronFurnaceBlockEntity::new,
					BcnIc2Machines.IRON_FURNACE).build());
	public static final BlockEntityType<RecyclerBlockEntity> RECYCLER = register("recycler",
			FabricBlockEntityTypeBuilder.create(RecyclerBlockEntity::new,
					BcnIc2Machines.RECYCLER).build());
	public static final BlockEntityType<MinerBlockEntity> MINER = register("miner",
			FabricBlockEntityTypeBuilder.create(MinerBlockEntity::new,
					BcnIc2Machines.MINER).build());
	public static final BlockEntityType<TerraformerBlockEntity> TERRAFORMER = register("terraformer",
			FabricBlockEntityTypeBuilder.create(TerraformerBlockEntity::new,
					BcnIc2Machines.TERRAFORMER).build());
	public static final BlockEntityType<TeslaCoilBlockEntity> TESLA_COIL = register("tesla_coil",
			FabricBlockEntityTypeBuilder.create(TeslaCoilBlockEntity::new,
					BcnIc2Machines.TESLA_COIL).build());
	public static final BlockEntityType<PersonalSafeBlockEntity> PERSONAL_SAFE = register("personal_safe",
			FabricBlockEntityTypeBuilder.create(PersonalSafeBlockEntity::new,
					BcnIc2Machines.PERSONAL_SAFE).build());
	public static final BlockEntityType<CropMatronBlockEntity> CROP_MATRON = register("crop_matron",
			FabricBlockEntityTypeBuilder.create(CropMatronBlockEntity::new,
					BcnIc2Machines.CROP_MATRON).build());

	private BcnIc2MachineEntities() {
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType<T> type) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Bcn.id(name), type);
	}

	public static void init() {
	}
}
