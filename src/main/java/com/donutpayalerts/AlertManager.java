package com.donutpayalerts;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;

/** Queues payments so each card gets its full 4 seconds. Client thread only. */
public final class AlertManager {
	public static final long DURATION_MS = 4000L;
	private static final int MAX_QUEUED = 10;

	private final Deque<Payment> queue = new ArrayDeque<>();
	private Payment current;
	private long startedAt;
	private int ticks;

	public void enqueue(Payment payment) {
		if (queue.size() >= MAX_QUEUED) {
			queue.removeFirst();
		}
		queue.addLast(payment);
	}

	/** Used by the test command: replaces whatever is showing. */
	public void showNow(Payment payment) {
		clear();
		queue.addLast(payment);
	}

	public void clear() {
		queue.clear();
		current = null;
	}

	public void tick(Minecraft client) {
		if (client.level == null || client.player == null) {
			return;
		}
		if (current != null && elapsedMs() >= DURATION_MS) {
			current = null;
		}
		if (current == null) {
			current = queue.pollFirst();
			if (current == null) {
				return;
			}
			startedAt = System.nanoTime();
			ticks = 0;
			AlertEffects.playSound(client, current.tier());
		}
		AlertEffects.spawnParticles(client, current.tier(), ticks++);
	}

	public Payment current() {
		return current;
	}

	public long elapsedMs() {
		return (System.nanoTime() - startedAt) / 1_000_000L;
	}
}
