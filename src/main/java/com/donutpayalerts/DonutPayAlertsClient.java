package com.donutpayalerts;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public final class DonutPayAlertsClient implements ClientModInitializer {
	public static final String MOD_ID = "donutpayalerts";

	@Override
	public void onInitializeClient() {
		PayAlertConfig config = PayAlertConfig.load();
		AlertManager alerts = new AlertManager();
		PaymentParser parser = new PaymentParser();

		// Only server game messages are read. ClientReceiveMessageEvents.CHAT
		// (player chat) is deliberately never registered.
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!config.enabled()) {
				return;
			}
			parser.parse(message.getString(), System.nanoTime() / 1_000_000L)
					.ifPresent(alerts::enqueue);
		});

		ClientTickEvents.END_CLIENT_TICK.register(alerts::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> alerts.clear());

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(MOD_ID, "payment_alert"),
				new AlertHud(alerts));

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				PayAlertCommand.register(dispatcher, config, alerts));
	}
}
