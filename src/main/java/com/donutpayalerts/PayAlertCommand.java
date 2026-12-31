package com.donutpayalerts;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public final class PayAlertCommand {
	private PayAlertCommand() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher,
			PayAlertConfig config, AlertManager alerts) {
		dispatcher.register(ClientCommands.literal("payalert")
				.then(ClientCommands.literal("test")
						.then(ClientCommands.argument("tier", IntegerArgumentType.integer(1, 4))
								.executes(context -> {
									AlertTier tier = AlertTier.byNumber(
											IntegerArgumentType.getInteger(context, "tier"));
									alerts.showNow(new Payment("TestPlayer", tier.minimum(), tier));
									context.getSource().sendFeedback(Component.literal(
											"[PayAlert] Previewing tier " + tier.number()));
									return Command.SINGLE_SUCCESS;
								})))
				.then(ClientCommands.literal("toggle")
						.executes(context -> {
							boolean enabled = config.toggle();
							if (!enabled) {
								alerts.clear();
							}
							context.getSource().sendFeedback(Component.literal(
									"[PayAlert] Alerts " + (enabled ? "enabled" : "disabled")));
							return Command.SINGLE_SUCCESS;
						})));
	}
}
