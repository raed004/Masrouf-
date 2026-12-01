package com.example.masrouf;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Money helpers (shared by the whole team).
 * Amounts are kept in millimes (1 DT = 1000 millimes) in a long, like the Tunisian dinar
 * with its 3 decimals, so there is never a rounding error.
 * This class has no Android code, so it is tested with plain JUnit (MoneyTest).
 */
public final class Money {

    /** Upper limit accepted for one amount: 1 000 000 DT. */
    public static final long MAX_AMOUNT = 1_000_000_000L;

    private Money() {
    }

    /**
     * Converts what the user typed into millimes: "12" -> 12000, "2.5" -> 2500, "2,500" -> 2500.
     * Returns -1 when the text is not a valid amount (empty, negative, more than 3 decimals, too big).
     */
    public static long parse(String text) {
        if (text == null) {
            return -1;
        }
        String s = text.trim().replace(',', '.');
        if (s.isEmpty()) {
            return -1;
        }
        try {
            BigDecimal value = new BigDecimal(s);
            if (value.signum() < 0) {
                return -1;
            }
            BigDecimal millimes = value.movePointRight(3);
            if (millimes.stripTrailingZeros().scale() > 0) {
                return -1; // more than 3 decimals: smaller than a millime
            }
            long result = millimes.longValueExact();
            return result > MAX_AMOUNT ? -1 : result;
        } catch (NumberFormatException | ArithmeticException e) {
            return -1;
        }
    }

    /** Millimes -> "12.500" (Tunisian style: 3 decimals). */
    public static String format(long millimes) {
        long abs = Math.abs(millimes);
        return String.format(Locale.US, "%s%d.%03d", millimes < 0 ? "-" : "", abs / 1000, abs % 1000);
    }

    /** Share of part in total, rounded, in percent (0 when total is 0). */
    public static int percent(long part, long total) {
        if (total <= 0 || part <= 0) {
            return 0;
        }
        return (int) Math.round(part * 100.0 / total);
    }

    /** Days left in the month, today included (always at least 1). */
    public static int daysLeftInMonth(int dayOfMonth, int daysInMonth) {
        return Math.max(1, daysInMonth - dayOfMonth + 1);
    }

    /** How much is still missing to reach the savings goal (0 when the goal is reachable). */
    public static long missingForGoal(long remaining, long goal) {
        return Math.max(0, goal - remaining);
    }

    /** What can be spent per day until the end of the month while keeping the goal aside. */
    public static long dailyLimit(long remaining, long goal, int daysLeft) {
        long spendable = remaining - goal;
        if (spendable <= 0) {
            return 0;
        }
        return spendable / Math.max(1, daysLeft);
    }
}
