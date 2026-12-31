package com.donutpayalerts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/** Local-only sounds and particles. Nothing is sent to the server. */
public final class AlertEffects {
	private static final DustParticleOptions GOLD = new DustParticleOptions(0xFFC93C, 1.2F);
	private static final RandomSource RANDOM = RandomSource.create();

	private AlertEffects() {
	}

	public static void playSound(Minecraft client, AlertTier tier) {
		switch (tier) {
			case ONE -> play(client, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.8F);
			case TWO -> play(client, SoundEvents.PLAYER_LEVELUP, 1.0F, 0.9F);
			case THREE -> play(client, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
			case FOUR -> {
				play(client, SoundEvents.ENDER_DRAGON_GROWL, 1.0F, 0.8F);
				play(client, SoundEvents.BEACON_ACTIVATE, 1.0F, 1.0F);
			}
		}
	}

	private static void play(Minecraft client, SoundEvent sound, float pitch, float volume) {
		client.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
	}

	public static void spawnParticles(Minecraft client, AlertTier tier, int tick) {
		switch (tier) {
			case ONE -> {
			}
			case TWO -> {
				if (tick < 40) {
					goldRing(client, tick);
				}
			}
			case THREE -> {
				if (tick <= 16 && tick % 8 == 0) {
					burst(client, 90, 0.35, ParticleTypes.FIREWORK);
					play(client, SoundEvents.FIREWORK_ROCKET_BLAST, 1.0F, 0.7F);
				}
			}
			case FOUR -> {
				if (tick <= 40 && tick % 8 == 0) {
					burst(client, 180, 0.55, ParticleTypes.FIREWORK);
					burst(client, 60, 0.30, ParticleTypes.END_ROD);
					burst(client, 80, 0.60, ParticleTypes.TOTEM_OF_UNDYING);
					play(client, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.0F, 0.8F);
				}
			}
		}
	}

	private static void goldRing(Minecraft client, int tick) {
		for (int i = 0; i < 6; i++) {
			double angle = tick * 0.25 + i * Math.PI / 3.0;
			client.level.addParticle(GOLD,
					client.player.getX() + Math.cos(angle) * 1.5,
					client.player.getY() + RANDOM.nextDouble() * 2.2,
					client.player.getZ() + Math.sin(angle) * 1.5,
					0.0, 0.05, 0.0);
		}
	}

	/** A spherical burst a few blocks ahead, so it is visible in first person. */
	private static void burst(Minecraft client, int count, double speed, ParticleOptions particle) {
		double yaw = Math.toRadians(client.player.getYRot());
		double x = client.player.getX() - Math.sin(yaw) * 6.0 + (RANDOM.nextDouble() - 0.5) * 4.0;
		double y = client.player.getY() + 3.0 + RANDOM.nextDouble() * 2.0;
		double z = client.player.getZ() + Math.cos(yaw) * 6.0 + (RANDOM.nextDouble() - 0.5) * 4.0;

		for (int i = 0; i < count; i++) {
			double vertical = RANDOM.nextDouble() * 2.0 - 1.0;
			double around = RANDOM.nextDouble() * Math.PI * 2.0;
			double flat = Math.sqrt(1.0 - vertical * vertical);
			client.level.addParticle(particle, x, y, z,
					Math.cos(around) * flat * speed,
					vertical * speed,
					Math.sin(around) * flat * speed);
		}
	}
}
