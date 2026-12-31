package com.donutpayalerts;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Remembers the on/off toggle between game sessions. */
public final class PayAlertConfig {
	private final Path file;
	private boolean enabled;

	private PayAlertConfig(Path file, boolean enabled) {
		this.file = file;
		this.enabled = enabled;
	}

	public static PayAlertConfig load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("donutpayalerts.txt");
		boolean enabled = true;
		try {
			if (Files.exists(file)) {
				enabled = !Files.readString(file).strip().equalsIgnoreCase("false");
			}
		} catch (IOException e) {
			System.err.println("[DonutPayAlerts] Could not read config: " + e.getMessage());
		}
		return new PayAlertConfig(file, enabled);
	}

	public boolean enabled() {
		return enabled;
	}

	public boolean toggle() {
		enabled = !enabled;
		try {
			Files.writeString(file, Boolean.toString(enabled));
		} catch (IOException e) {
			System.err.println("[DonutPayAlerts] Could not save config: " + e.getMessage());
		}
		return enabled;
	}
}
