package com.civilizationfrontier.bcn.mixin;

import com.civilizationfrontier.bcn.skills.BcnSkillTiers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 探知距離係数パッシブ(挑発の威圧, 沈黙の殺気).
 *
 * TargetingConditions.test の距離判定 (distanceToSqr > (range*visibility)^2)
 * に潜り込み、ターゲットがパッシブ保持プレイヤーなら実効距離を書き換える.
 * 距離側を変換するので実効探知半径は
 *   radius' = max(range * visibility, 2) * (1 - 0.04 * aura) + 2 * presence
 * となる. 威圧は加算メートル、殺気は乗算割引で、両方持つ場合は
 * 基礎半径への殺気割引を先に、威圧加算を後に適用する合成とする.
 *
 * なお isCombat=false (非戦闘ターゲット) の条件では補正しない.
 */
@Mixin(TargetingConditions.class)
public abstract class TargetingConditionsMixin {
	@Shadow
	private boolean isCombat;

	@Unique
	private final java.util.Map<java.util.UUID, Long> bcn$detectLogAt = new java.util.HashMap<>();

	@Redirect(method = "test(Lnet/minecraft/server/level/ServerLevel;"
			+ "Lnet/minecraft/world/entity/LivingEntity;"
			+ "Lnet/minecraft/world/entity/LivingEntity;)Z",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/LivingEntity;distanceToSqr(DDD)D"))
	private double bcn$detectionDistanceSqr(LivingEntity attacker, double x, double y, double z,
			ServerLevel level, LivingEntity attackerArg, LivingEntity target) {
		double distSqr = attacker.distanceToSqr(x, y, z);
		if (!this.isCombat || !(target instanceof Player player)) {
			return distSqr;
		}
		int presence = BcnSkillTiers.presenceTier(player);
		int aura = BcnSkillTiers.auraTier(player);
		if (presence <= 0 && aura <= 0) {
			return distSqr;
		}
		long now = level.getGameTime();
		java.util.UUID key = attacker.getUUID();
		if (now - bcn$detectLogAt.getOrDefault(key, -1000L) >= 100) {
			bcn$detectLogAt.put(key, now);
			System.out.println("[bcn] detect presence=" + presence + " aura=" + aura
					+ " by " + attacker.getType() + " vs " + player.getName().getString());
		}
		double dist = Math.max(0.0, Math.sqrt(distSqr) - presence * 2.0);
		dist /= 1.0 - aura * 0.04;
		return dist * dist;
	}
}
