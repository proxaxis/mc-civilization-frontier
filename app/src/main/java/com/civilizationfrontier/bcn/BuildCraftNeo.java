package com.civilizationfrontier.bcn;

import com.civilizationfrontier.bcn.block.BcnBlocks;
import com.civilizationfrontier.bcn.block.entity.MachineBlockEntities;
import com.civilizationfrontier.bcn.energy.BcnProcessingRecipes;
import com.civilizationfrontier.bcn.entity.BcnEntities;
import com.civilizationfrontier.bcn.fluid.BcnFluids;
import com.civilizationfrontier.bcn.item.BcnItemGroup;
import com.civilizationfrontier.bcn.item.BcnItems;
import com.civilizationfrontier.bcn.worldgen.BcnFeatures;
import com.civilizationfrontier.bcn.economy.BcnCastTest;
import com.civilizationfrontier.bcn.economy.BcnEconomy;
import com.civilizationfrontier.bcn.railway.BcnRailway;
import com.civilizationfrontier.bcn.skills.BcnHungerHooks;
import com.civilizationfrontier.bcn.worldgen.BcnWorldgen;
import net.fabricmc.api.ModInitializer;

public class BuildCraftNeo implements ModInitializer {
	public static final String MOD_ID = "bcn";

	@Override
	public void onInitialize() {
		BcnFluids.init();
		BcnBlocks.init();
		MachineBlockEntities.init();
		com.civilizationfrontier.bcn.item.BcnComponents.init();
		BcnItems.init();
		com.civilizationfrontier.bcn.item.BcnIc2Mats.init();
		com.civilizationfrontier.bcn.item.BcnIc2Gear.init();
		com.civilizationfrontier.bcn.item.BcnIc2Extra.init();
		com.civilizationfrontier.bcn.item.BcnPrParts.init();
		com.civilizationfrontier.bcn.item.BcnBcExtraItems.init();
		com.civilizationfrontier.bcn.block.BcnIc2Machines.init();
		com.civilizationfrontier.bcn.block.BcnPrDevices.init();
		com.civilizationfrontier.bcn.block.BcnBcExtraBlocks.init();
		com.civilizationfrontier.bcn.lp.BcnLpExtras.init();
		BcnEntities.init();
		BcnItemGroup.init();
		BcnFeatures.init();
		BcnWorldgen.init();
		BcnEconomy.init();
		BcnCastTest.init();
		BcnRailway.init();
		BcnCommands.init();
		BcnProcessingRecipes.init();
		BcnHungerHooks.init();
		com.civilizationfrontier.bcn.skills.BcnSpecialMechanics.init();
		com.civilizationfrontier.bcn.skills.BcnCombatHooks.init();
		com.civilizationfrontier.bcn.skills.BcnPassiveAuras.init();
		com.civilizationfrontier.bcn.skills.SpellMechanicImpacts.register();
	}
}
