package com.civilizationfrontier.bcn.block;

import com.civilizationfrontier.bcn.block.entity.BcnIc2MachineEntities;
import com.civilizationfrontier.bcn.block.entity.TeslaCoilBlockEntity;
import com.civilizationfrontier.bcn.energy.block.MjMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** テスラコイルブロック. */
public class BcnTeslaCoilBlock extends MjMachineBlock {

	public BcnTeslaCoilBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TeslaCoilBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
			BlockEntityType<T> type) {
		return ticker(type, BcnIc2MachineEntities.TESLA_COIL, TeslaCoilBlockEntity::tick);
	}
}
