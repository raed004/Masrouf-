package com.example.masrouf;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Local unit tests of the money logic (run with: Run 'MoneyTest' in Android Studio). */
public class MoneyTest {

    @Test
    public void parse_acceptsTunisianFormats() {
        assertEquals(12000, Money.parse("12"));
        assertEquals(2500, Money.parse("2.5"));
        assertEquals(2500, Money.parse("2,500"));
        assertEquals(300000, Money.parse(" 300.000 "));
        assertEquals(1, Money.parse("0.001"));
        assertEquals(0, Money.parse("0"));
    }

    @Test
    public void parse_rejectsInvalidAmounts() {
        assertEquals(-1, Money.parse(""));
        assertEquals(-1, Money.parse(null));
        assertEquals(-1, Money.parse("abc"));
        assertEquals(-1, Money.parse("-5"));
        assertEquals(-1, Money.parse("1.2345"));
        assertEquals(-1, Money.parse("2000000"));
    }

    @Test
    public void format_usesThreeDecimals() {
        assertEquals("12.500", Money.format(12500));
        assertEquals("0.005", Money.format(5));
        assertEquals("-3.250", Money.format(-3250));
        assertEquals("0.000", Money.format(0));
    }

    @Test
    public void percent_isRoundedAndSafe() {
        assertEquals(0, Money.percent(10, 0));
        assertEquals(33, Money.percent(1, 3));
        assertEquals(150, Money.percent(450000, 300000));
    }

    @Test
    public void goal_dailyLimitAndMissing() {
        assertEquals(10, Money.daysLeftInMonth(21, 30));
        assertEquals(1, Money.daysLeftInMonth(31, 31));
        // 150 DT left, goal 50 DT, 10 days -> 10 DT per day
        assertEquals(10000, Money.dailyLimit(150000, 50000, 10));
        assertEquals(0, Money.missingForGoal(150000, 50000));
        // 30 DT left, goal 50 DT -> 20 DT missing, nothing to spend per day
        assertEquals(20000, Money.missingForGoal(30000, 50000));
        assertEquals(0, Money.dailyLimit(30000, 50000, 10));
    }
}
