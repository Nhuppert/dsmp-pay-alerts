package com.donutpayalerts;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PaymentParser {
	private static final long DUPLICATE_WINDOW_MS = 1000L;
	private static final Pattern FORMATTING = Pattern.compile("\u00A7.");

	// The whole line must match. Anything with a prefix such as "Bob: ",
	// "[Rank] Bob » " or "Bob whispers: " is therefore rejected, as is "You paid ...".
	private static final Pattern PAYMENT = Pattern.compile(
			"(\\.?[A-Za-z0-9_]{1,16}) paid you \\$"
					+ "((?:\\d{1,3}(?:,\\d{3})+|\\d{1,15})(?:\\.\\d{1,4})?)"
					+ "([KkMmBbTt])?\\.?");

	private final Map<String, Long> recent = new HashMap<>();

	public Optional<Payment> parse(String raw, long nowMs) {
		if (raw == null || raw.length() > 128 || raw.indexOf('\n') >= 0) {
			return Optional.empty();
		}
		String line = FORMATTING.matcher(raw).replaceAll("").strip();
		Matcher matcher = PAYMENT.matcher(line);
		if (!matcher.matches() || matcher.group(1).equalsIgnoreCase("you")) {
			return Optional.empty();
		}

		BigDecimal amount = new BigDecimal(matcher.group(2).replace(",", ""))
				.scaleByPowerOfTen(exponent(matcher.group(3)));
		Optional<AlertTier> tier = AlertTier.forAmount(amount);
		if (tier.isEmpty()) {
			return Optional.empty();
		}

		recent.values().removeIf(seen -> nowMs - seen >= DUPLICATE_WINDOW_MS);
		if (recent.putIfAbsent(line.toLowerCase(Locale.ROOT), nowMs) != null) {
			return Optional.empty();
		}
		return Optional.of(new Payment(matcher.group(1), amount, tier.get()));
	}

	private static int exponent(String suffix) {
		if (suffix == null) {
			return 0;
		}
		return switch (suffix.toUpperCase(Locale.ROOT)) {
			case "K" -> 3;
			case "M" -> 6;
			case "B" -> 9;
			case "T" -> 12;
			default -> 0;
		};
	}
}
