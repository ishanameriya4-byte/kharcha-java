package kharcha;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** The calculations of the app. No database or web code, so they are easy to test. All money is in paise. */
public class BudgetRules {
    /** Days left in the month, counting today. */
    public static int daysLeft(LocalDate today) {
        return today.lengthOfMonth() - today.getDayOfMonth() + 1;
    }

    /**
     * What can still be spent today. The budget left at the start of today is shared equally over the days left,
     * and what was already spent today is taken off.
     */
    public static long safeToday(long budget, long spentThisMonth, long spentToday, LocalDate today) {
        long leftThisMorning = Math.max(0, budget - (spentThisMonth - spentToday));
        return Math.max(0, leftThisMorning / daysLeft(today) - spentToday);
    }

    /** Spending at the end of the month if it goes on at the same pace. */
    public static long forecast(long spentThisMonth, LocalDate today) {
        return Math.round((double) spentThisMonth / today.getDayOfMonth() * today.lengthOfMonth());
    }

    /** In the first week, one big bill such as rent would make the forecast meaningless. */
    public static boolean canForecast(LocalDate today) {
        return today.getDayOfMonth() >= 7;
    }

    /** How much to save each month to reach a goal in time. With under a month left, everything that remains. */
    public static long monthlySaving(Goal goal, LocalDate today) {
        double months = Math.max(1, ChronoUnit.DAYS.between(today, goal.deadline()) / 30.44);
        return (long) Math.ceil(goal.left() / months);
    }

    public static double percent(long part, long whole) {
        return whole > 0 ? 100.0 * part / whole : 0;
    }

    /** Percentage of income that is not spent. Negative if more is spent than earned. */
    public static double savingsRate(long income, long spent) {
        return percent(income - spent, income);
    }
}
