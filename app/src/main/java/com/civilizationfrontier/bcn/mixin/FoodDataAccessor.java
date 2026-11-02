package com.civilizationfrontier.bcn.mixin;

import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FoodData.class)
public interface FoodDataAccessor {
	@Accessor("exhaustionLevel")
	float bcn$getExhaustion();

	@Accessor("exhaustionLevel")
	void bcn$setExhaustion(float exhaustion);
}
