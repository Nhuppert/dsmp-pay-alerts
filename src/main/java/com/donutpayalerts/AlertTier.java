package com.donutpayalerts;

import java.math.BigDecimal;
import java.util.Optional;

public enum AlertTier {
	ONE(1, "1000000", "PAYMENT RECEIVED", 0xFF55FF7F),
	TWO(2, "10000000", "BIG PAYMENT", 0xFFFFC93C),
	THREE(3, "100000000", "HUGE PAYMENT", 0xFFFF66FF),
	FOUR(4, "1000000000", "BILLION DOLLAR PAYMENT", 0xFF66F0FF);

	private final int number;
	private final BigDecimal minimum;
	private final String title;
	private final int accent;

	AlertTier(int number, String minimum, String title, int accent) {
		this.number = number;
		this.minimum = new BigDecimal(minimum);
		this.title = title;
		this.accent = accent;
	}

	public int number() {
		return number;
	}

	public BigDecimal minimum() {
		return minimum;
	}

	public String title() {
		return title;
	}

	public int accent() {
		return accent;
	}

	public static Optional<AlertTier> forAmount(BigDecimal amount) {
		AlertTier match = null;
		for (AlertTier tier : values()) {
			if (amount.compareTo(tier.minimum) >= 0) {
				match = tier;
			}
		}
		return Optional.ofNullable(match);
	}

	public static AlertTier byNumber(int number) {
		return values()[number - 1];
	}
}
