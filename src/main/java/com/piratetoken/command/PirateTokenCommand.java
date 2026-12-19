package com.piratetoken.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.piratetoken.chest.PirateJackpotEffectManager;
import com.piratetoken.data.GoldenDayState;
import com.piratetoken.data.PirateTokenSavedData;
import com.piratetoken.data.RewardType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public final class PirateTokenCommand {
	private PirateTokenCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<CommandSourceStack> oddsNode = Commands.literal("odds")
					.executes(PirateTokenCommand::queryAllOdds);

			LiteralArgumentBuilder<CommandSourceStack> setNode = Commands.literal("set")
					.then(Commands.argument("denominator", IntegerArgumentType.integer(1))
							.executes(ctx -> setOdds(ctx, RewardType.PIRATE_TOKEN)));

			LiteralArgumentBuilder<CommandSourceStack> resetNode = Commands.literal("reset")
					.executes(PirateTokenCommand::resetAllOdds);

			LiteralArgumentBuilder<CommandSourceStack> defaultNode = Commands.literal("default")
					.executes(PirateTokenCommand::resetAllOdds);

			for (RewardType type : RewardType.values()) {
				oddsNode.then(Commands.literal(type.id())
						.executes(ctx -> querySingleOdds(ctx, type)));
				setNode.then(Commands.literal(type.id())
						.then(Commands.argument("denominator", IntegerArgumentType.integer(1))
								.executes(ctx -> setOdds(ctx, type))));
				resetNode.then(Commands.literal(type.id())
						.executes(ctx -> resetSingleOdds(ctx, type)));
				defaultNode.then(Commands.literal(type.id())
						.executes(ctx -> resetSingleOdds(ctx, type)));
			}

			oddsNode.then(setNode);
			oddsNode.then(resetNode);
			oddsNode.then(defaultNode);

			LiteralArgumentBuilder<CommandSourceStack> goldenDayNode = Commands.literal("goldenday")
					.executes(PirateTokenCommand::queryGoldenDay)
					.then(Commands.literal("auto").executes(ctx -> setGoldenDay(ctx, Optional.empty())));
			for (GoldenDayState state : GoldenDayState.values()) {
				goldenDayNode.then(Commands.literal(state.id())
						.executes(ctx -> setGoldenDay(ctx, Optional.of(state))));
			}

			dispatcher.register(
					Commands.literal("piratetoken")
							.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
							.then(oddsNode)
							.then(goldenDayNode)
							.then(Commands.literal("reset").executes(PirateTokenCommand::resetAllOdds))
			);
		});
	}

	private static int queryAllOdds(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		MinecraftServer server = source.getServer();
		PirateTokenSavedData data = PirateTokenSavedData.get(server);
		GoldenDayState dayState = data.getCurrentGoldenDayState(server.overworld().getOverworldClockTime() / 24000L);

		source.sendSuccess(() -> Component.literal("=== Treasure Hunters Odds (" + dayState.displayName() + ") ===")
				.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

		for (RewardType type : RewardType.values()) {
			int base = data.getBaseOdds(type);
			int effective = data.getEffectiveOdds(type, dayState);
			String suffix = (effective != base)
					? " -> 1 in " + fmt(effective) + " (boosted!)"
					: (data.isDefault(type) ? " (default)" : " (custom)");
			source.sendSuccess(() -> Component.literal(" - " + type.displayName() + " [" + type.id() + "]: 1 in " + fmt(base) + suffix)
					.withStyle(effective != base ? ChatFormatting.YELLOW : ChatFormatting.GRAY), false);
		}
		return RewardType.values().length;
	}

	private static int querySingleOdds(CommandContext<CommandSourceStack> context, RewardType type) {
		CommandSourceStack source = context.getSource();
		MinecraftServer server = source.getServer();
		PirateTokenSavedData data = PirateTokenSavedData.get(server);
		GoldenDayState dayState = data.getCurrentGoldenDayState(server.overworld().getOverworldClockTime() / 24000L);

		int base = data.getBaseOdds(type);
		int effective = data.getEffectiveOdds(type, dayState);
		String msg = type.displayName() + " odds: 1 in " + fmt(base)
				+ (effective != base ? " (currently 1 in " + fmt(effective) + " during " + dayState.displayName() + ")" : "");
		source.sendSuccess(() -> Component.literal(msg).withStyle(ChatFormatting.GOLD), false);
		return effective;
	}

	private static int setOdds(CommandContext<CommandSourceStack> context, RewardType type) {
		CommandSourceStack source = context.getSource();
		int denominator = IntegerArgumentType.getInteger(context, "denominator");
		PirateTokenSavedData data = PirateTokenSavedData.get(source.getServer());
		data.setBaseOdds(type, denominator);

		source.sendSuccess(
				() -> Component.literal(type.displayName() + " base odds set to 1 in " + fmt(denominator) + ".")
						.withStyle(ChatFormatting.GREEN),
				true
		);
		return denominator;
	}

	private static int resetSingleOdds(CommandContext<CommandSourceStack> context, RewardType type) {
		CommandSourceStack source = context.getSource();
		PirateTokenSavedData data = PirateTokenSavedData.get(source.getServer());
		data.resetBaseOdds(type);

		source.sendSuccess(
				() -> Component.literal(type.displayName() + " odds reset to default (1 in " + fmt(type.defaultDenominator()) + ").")
						.withStyle(ChatFormatting.YELLOW),
				true
		);
		return type.defaultDenominator();
	}

	private static int resetAllOdds(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		PirateTokenSavedData data = PirateTokenSavedData.get(source.getServer());
		data.resetAllOdds();

		source.sendSuccess(
				() -> Component.literal("All Treasure Hunters reward odds reset to defaults.").withStyle(ChatFormatting.YELLOW),
				true
		);
		return 1;
	}

	private static int queryGoldenDay(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		MinecraftServer server = source.getServer();
		PirateTokenSavedData data = PirateTokenSavedData.get(server);
		long worldDay = server.overworld().getOverworldClockTime() / 24000L;
		GoldenDayState active = data.getCurrentGoldenDayState(worldDay);
		String mode = data.getGoldenDayOverride().isPresent() ? "manual override" : "automatic calendar";

		source.sendSuccess(
				() -> Component.literal("World Day " + (worldDay + 1) + " | Active State: " + active.displayName() + " (" + mode + ")")
						.withStyle(ChatFormatting.GOLD),
				false
		);
		return active.hotbarTier();
	}

	private static int setGoldenDay(CommandContext<CommandSourceStack> context, Optional<GoldenDayState> override) {
		CommandSourceStack source = context.getSource();
		MinecraftServer server = source.getServer();
		PirateTokenSavedData data = PirateTokenSavedData.get(server);
		data.setGoldenDayOverride(override);
		PirateJackpotEffectManager.syncGoldenDayToAll(server);

		String msg = override
				.map(state -> "Golden Day manually set to: " + state.displayName())
				.orElse("Golden Day returned to automatic calendar schedule.");
		source.sendSuccess(() -> Component.literal(msg).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
		return 1;
	}

	private static String fmt(int value) {
		return NumberFormat.getIntegerInstance(Locale.US).format(value);
	}
}
