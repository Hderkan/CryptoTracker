package com.example.cryptotracker.presentation.util;

import androidx.annotation.NonNull;

import java.text.NumberFormat;
import java.util.Locale;

/** Formats market figures for display. Prices are quoted in USD, so the US locale is fixed. */
public final class Formatters {

    private static final double TRILLION = 1_000_000_000_000d;
    private static final double BILLION = 1_000_000_000d;
    private static final double MILLION = 1_000_000d;

    private Formatters() {
    }

    /** Uses up to six decimals below one dollar so low-priced coins do not render as $0.00. */
    @NonNull
    public static String formatPrice(double price) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        if (price != 0 && Math.abs(price) < 1) {
            format.setMaximumFractionDigits(6);
        }
        return format.format(price);
    }

    /** Signed percentage, e.g. {@code +2.34%} or {@code -0.87%}. */
    @NonNull
    public static String formatPercent(double percent) {
        return String.format(Locale.US, "%+.2f%%", percent);
    }

    /** Abbreviates large amounts, e.g. {@code $1.32T}, {@code $845.20B}, {@code $12.50M}. */
    @NonNull
    public static String formatCompactCurrency(double amount) {
        double abs = Math.abs(amount);
        if (abs >= TRILLION) {
            return String.format(Locale.US, "$%.2fT", amount / TRILLION);
        }
        if (abs >= BILLION) {
            return String.format(Locale.US, "$%.2fB", amount / BILLION);
        }
        if (abs >= MILLION) {
            return String.format(Locale.US, "$%.2fM", amount / MILLION);
        }
        return formatPrice(amount);
    }
}
