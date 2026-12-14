package com.civilizationfrontier.bcn.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/**
 * ナノセイバー (task-223). 右クリックで ON/OFF 切替
 * (状態は custom_data コンポーネント, ON 中はグリント表示).
 * ON 中は高攻撃力 + 毎 tick と攻撃毎に MJ を消費する.
 */
public class NanoSaberItem extends MjPoweredItem {

	private static final String TAG_ON = "on";
	private static final int COST_PER_HIT = 200;
	private static final int COST_PER_TICK = 2;
	private static final float BONUS_DAMAGE = 16.0F;

	public NanoSaberItem(int capacity, int rate, Properties properties) {
		super(capacity, rate, 0x33CCAA, properties.stacksTo(1));
	}

	public static boolean isOn(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().getBooleanOr(TAG_ON, false);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide()) {
			boolean next = !isOn(stack);
			if (next && !hasCharge(stack, COST_PER_HIT)) {
				return InteractionResult.FAIL;
			}
			CustomData.update(DataComponents.CUSTOM_DATA, stack,
					tag -> tag.putBoolean(TAG_ON, next));
			stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, next ? true : null);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public float getAttackDamageBonus(Entity target, float baseAttackDamage, DamageSource source) {
		return baseAttackDamage + (isOn(currentStack(source)) ? BONUS_DAMAGE : 0.0F);
	}

	/** source から攻撃者のスタックを拾う簡易手段: 呼出側で上書き可. */
	private ItemStack currentStack(DamageSource source) {
		Entity attacker = source.getEntity();
		if (attacker instanceof LivingEntity living) {
			return living.getMainHandItem();
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (isOn(stack)) {
			drain(stack, COST_PER_HIT);
		}
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (isOn(stack) && (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND)) {
			if (!drain(stack, COST_PER_TICK)) {
				CustomData.update(DataComponents.CUSTOM_DATA, stack,
						tag -> tag.putBoolean(TAG_ON, false));
				stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, null);
			}
		}
	}
}
