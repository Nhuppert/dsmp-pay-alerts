package com.donutpayalerts;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Payment(String sender, BigDecimal amount, AlertTier tier) {
	private static final String[] SUFFIXES = {"T", "B", "M", "K"};
	private static final int[] POWERS = {12, 9, 6, 3};

	/** Rounds down, so $9.999M never displays as $10M while still being tier 1. */
	public String formattedAmount() {
		for (int i = 0; i < POWERS.length; i++) {
			BigDecimal unit = BigDecimal.ONE.scaleByPowerOfTen(POWERS[i]);
			if (amount.compareTo(unit) >= 0) {
				return "$" + trim(amount.divide(unit, 2, RoundingMode.DOWN)) + SUFFIXES[i];
			}
		}
		return "$" + trim(amount.setScale(2, RoundingMode.DOWN));
	}

	private static String trim(BigDecimal value) {
		return value.stripTrailingZeros().toPlainString();
	}
}
