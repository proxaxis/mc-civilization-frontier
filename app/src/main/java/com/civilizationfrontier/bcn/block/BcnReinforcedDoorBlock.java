package com.civilizationfrontier.bcn.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** 強化ドア (DoorBlock の protected コンストラクタを公開するための薄い subclass). */
public class BcnReinforcedDoorBlock extends DoorBlock {

	public BcnReinforcedDoorBlock(BlockSetType type, Properties properties) {
		super(type, properties);
	}
}
