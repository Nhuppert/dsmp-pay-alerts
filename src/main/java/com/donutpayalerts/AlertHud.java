package com.donutpayalerts;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public final class AlertHud implements HudElement {
	private static final long FADE_IN_MS = 350L;
	private static final long FADE_OUT_MS = 600L;
	private static final long FLASH_MS = 900L;
	private static final int HEIGHT = 46;
	private static final int TOP = 8;
	private static final float AMOUNT_SCALE = 1.5F;

	private final AlertManager alerts;

	public AlertHud(AlertManager alerts) {
		this.alerts = alerts;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Payment payment = alerts.current();
		long age = payment == null ? 0L : alerts.elapsedMs();
		if (payment == null || age >= AlertManager.DURATION_MS) {
			return;
		}

		float fadeIn = Math.min(1.0F, age / (float) FADE_IN_MS);
		float fadeOut = Math.min(1.0F, (AlertManager.DURATION_MS - age) / (float) FADE_OUT_MS);
		float alpha = Math.min(fadeIn, fadeOut);
		float eased = 1.0F - (float) Math.pow(1.0F - fadeIn, 3);

		AlertTier tier = payment.tier();
		if (tier == AlertTier.FOUR && age < FLASH_MS) {
			drawEdgeFlash(graphics, 1.0F - age / (float) FLASH_MS);
		}

		Font font = Minecraft.getInstance().font;
		String amount = payment.formattedAmount();
		String from = "from " + payment.sender();
		int contentWidth = Math.max(font.width(tier.title()),
				Math.max(font.width(from), (int) (font.width(amount) * AMOUNT_SCALE)));
		int width = Math.max(180, contentWidth + 36);
		int x = (graphics.guiWidth() - width) / 2;
		int y = Math.round(Mth.lerp(eased, -HEIGHT, TOP));

		int accent = accent(tier, age, 0.0F);
		if (tier == AlertTier.THREE || tier == AlertTier.FOUR) {
			float pulse = 0.65F + 0.35F * Mth.sin(age / 160.0F);
			for (int ring = 4; ring >= 1; ring--) {
				border(graphics, x - ring, y - ring, width + ring * 2, HEIGHT + ring * 2,
						fade(accent, alpha * pulse * (0.45F - ring * 0.09F)));
			}
		}

		int background = tier == AlertTier.TWO ? 0xFF3A2A00 : 0xFF101018;
		graphics.fill(x, y, x + width, y + HEIGHT, fade(background, alpha * 0.9F));
		if (tier == AlertTier.THREE) {
			for (int column = 0; column < width; column += 4) {
				int color = accent(tier, age, column / (float) width);
				int right = x + Math.min(column + 4, width);
				graphics.fill(x + column, y, right, y + 2, fade(color, alpha));
				graphics.fill(x + column, y + HEIGHT - 2, right, y + HEIGHT, fade(color, alpha));
			}
		} else {
			border(graphics, x, y, width, HEIGHT, fade(accent, alpha));
		}

		int center = x + width / 2;
		centered(graphics, font, tier.title(), center, y + 6, fade(accent, alpha));

		graphics.pose().pushMatrix();
		graphics.pose().translate(center, y + 17);
		graphics.pose().scale(AMOUNT_SCALE);
		centered(graphics, font, amount, 0, 0, fade(0xFFFFFFFF, alpha));
		graphics.pose().popMatrix();

		centered(graphics, font, from, center, y + 33, fade(0xFFCCCCCC, alpha));
	}

	private static int accent(AlertTier tier, long age, float offset) {
		if (tier != AlertTier.THREE) {
			return tier.accent();
		}
		float hue = (age / 2000.0F + offset) % 1.0F;
		return 0xFF000000 | Mth.hsvToRgb(hue, 0.75F, 1.0F);
	}

	private static void centered(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) {
		// Skip nearly invisible text to avoid a one-frame pop at the ends of the fade.
		if ((color >>> 24) > 8) {
			graphics.text(font, text, x - font.width(text) / 2, y, color, true);
		}
	}

	private static void border(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
		graphics.fill(x, y, x + width, y + 1, color);
		graphics.fill(x, y + height - 1, x + width, y + height, color);
		graphics.fill(x, y + 1, x + 1, y + height - 1, color);
		graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
	}

	/** One soft flash that fades out; it does not strobe. */
	private static void drawEdgeFlash(GuiGraphicsExtractor graphics, float strength) {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int depth = Math.max(16, Math.min(width, height) / 6);
		for (int i = 0; i < depth; i += 2) {
			float falloff = 1.0F - i / (float) depth;
			int color = fade(0xFFFFE680, strength * falloff * falloff * 0.8F);
			graphics.fill(i, i, width - i, i + 2, color);
			graphics.fill(i, height - i - 2, width - i, height - i, color);
			graphics.fill(i, i + 2, i + 2, height - i - 2, color);
			graphics.fill(width - i - 2, i + 2, width - i, height - i - 2, color);
		}
	}

	private static int fade(int argb, float alpha) {
		int a = Math.round((argb >>> 24) * Mth.clamp(alpha, 0.0F, 1.0F));
		return (a << 24) | (argb & 0x00FFFFFF);
	}
}
