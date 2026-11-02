package com.civilizationfrontier.bcn;

import com.civilizationfrontier.bcn.energy.BcnEfp;
import com.civilizationfrontier.bcn.energy.MjReceiver;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 開発・検証用コマンド.
 *
 * - `/bcn_mj <pos> <amount>`: 指定位置の {@link MjReceiver} へ MJ パケットを直接送る.
 *   発電機実装までの暫定給電経路としても使える.
 * - `/bcn_efp <amount>`: `cfb_efp` スコアボードへ直接加算する (EFP 連携の検証用).
 */
public final class BcnCommands {

	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> d) {
		d.register(Commands.literal("bcn_mj")
				.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.then(Commands.argument("pos", BlockPosArgument.blockPos())
						.then(Commands.argument("amount", LongArgumentType.longArg(1))
								.executes(ctx -> feedMj(ctx.getSource(),
										BlockPosArgument.getLoadedBlockPos(ctx, "pos"),
										LongArgumentType.getLong(ctx, "amount"))))));
		d.register(Commands.literal("bcn_efp")
				.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.then(Commands.argument("amount", LongArgumentType.longArg())
						.executes(ctx -> addEfp(ctx.getSource(),
								LongArgumentType.getLong(ctx, "amount")))));
		d.register(Commands.literal("bcn_wall")
				.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.executes(ctx -> spawnWall(ctx.getSource())));
		d.register(Commands.literal("bcn_clone")
				.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.executes(ctx -> spawnClone(ctx.getSource())));
		d.register(Commands.literal("bcn_bond")
				.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.then(Commands.argument("target",
								net.minecraft.commands.arguments.EntityArgument.entity())
						.executes(ctx -> bond(ctx.getSource(),
								net.minecraft.commands.arguments.EntityArgument
										.getEntity(ctx, "target")))));
		d.register(Commands.literal("bcn_tier")
				.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.then(Commands.argument("category",
								com.mojang.brigadier.arguments.StringArgumentType.word())
						.then(Commands.argument("base",
								com.mojang.brigadier.arguments.StringArgumentType.word())
								.then(Commands.argument("tier",
												com.mojang.brigadier.arguments.IntegerArgumentType
														.integer(-1, 5))
										.executes(ctx -> debugTier(ctx.getSource(),
												com.mojang.brigadier.arguments.StringArgumentType
														.getString(ctx, "category"),
												com.mojang.brigadier.arguments.StringArgumentType
														.getString(ctx, "base"),
												com.mojang.brigadier.arguments.IntegerArgumentType
														.getInteger(ctx, "tier")))))));
	}

	private static int bond(CommandSourceStack src, net.minecraft.world.entity.Entity target) {
		if (!(src.getEntity() instanceof net.minecraft.server.level.ServerPlayer caster)) {
			src.sendSystemMessage(Component.literal("only players can bond"));
			return 0;
		}
		if (!(target instanceof net.minecraft.world.entity.LivingEntity living)) {
			src.sendSystemMessage(Component.literal("target must be a living entity"));
			return 0;
		}
		com.civilizationfrontier.bcn.skills.BcnCombatHooks.applyMartyrBond(caster, living);
		src.sendSystemMessage(Component.literal("bonded " + target.getUUID() + " to " + caster.getName().getString()));
		return 1;
	}

	private static int debugTier(CommandSourceStack src, String category, String base, int tier) {
		if (!(src.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) {
			src.sendSystemMessage(Component.literal("only players can set debug tiers"));
			return 0;
		}
		com.civilizationfrontier.bcn.skills.BcnSkillTiers
				.setDebugTier(player, category, base, tier);
		src.sendSystemMessage(Component.literal(
				"debug tier " + category + "/" + base + " = " + tier));
		return 1;
	}

	private static int spawnWall(CommandSourceStack src) {
		var entity = com.civilizationfrontier.bcn.skills.BcnSpecialMechanics
				.spawnEnduranceWall(src.getEntity() instanceof net.minecraft.world.entity.LivingEntity living
						? living : null);
		if (entity == null) {
			src.sendSystemMessage(Component.literal("wall spawn failed"));
			return 0;
		}
		src.sendSystemMessage(Component.literal("wall spawned: " + entity.getUUID()));
		return 1;
	}

	private static int spawnClone(CommandSourceStack src) {
		if (!(src.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) {
			src.sendSystemMessage(Component.literal("only players can spawn clones"));
			return 0;
		}
		var clone = com.civilizationfrontier.bcn.skills.BcnSpecialMechanics.spawnShadowClone(player);
		src.sendSystemMessage(Component.literal("clone spawned: " + clone.getUUID()));
		return 1;
	}

	private static int feedMj(CommandSourceStack src, BlockPos pos, long amount) {
		BlockEntity be = src.getLevel().getBlockEntity(pos);
		if (!(be instanceof MjReceiver receiver)) {
			src.sendSystemMessage(Component.literal("no MJ receiver at " + pos.toShortString()));
			return 0;
		}
		// 受信側の許容パケット圧に合わせて分割給電する
		double fed = 0;
		long remaining = amount;
		while (remaining > 0) {
			double packet = Math.min(remaining, 51);
			double accepted = receiver.receive(packet, Direction.UP);
			if (accepted <= 0) break;
			fed += accepted;
			remaining -= accepted;
		}
		src.sendSystemMessage(Component.literal("fed " + fed + " MJ to " + pos.toShortString()));
		return (int) Math.min(fed, Integer.MAX_VALUE);
	}

	private static int addEfp(CommandSourceStack src, long amount) {
		long total = BcnEfp.add(src.getServer(), amount);
		src.sendSystemMessage(Component.literal("EFP +" + amount + " (total: " + total + ")"));
		return 1;
	}
}
