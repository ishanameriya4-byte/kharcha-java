package kharcha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BudgetRulesTest {
    private static final LocalDate APRIL_1 = LocalDate.of(2027, 4, 1);

    private static long rupees(long amount) {
        return amount * 100;
    }

    @Test
    void daysLeftCountsToday() {
        assertEquals(30, BudgetRules.daysLeft(APRIL_1));
        assertEquals(1, BudgetRules.daysLeft(LocalDate.of(2028, 2, 29)));
    }

    @Test
    void safeAmountSharesTheBudgetOverTheDaysLeft() {
        assertEquals(rupees(100), BudgetRules.safeToday(rupees(3000), 0, 0, APRIL_1));
        assertEquals(rupees(60), BudgetRules.safeToday(rupees(3000), rupees(40), rupees(40), APRIL_1));
        assertEquals(0, BudgetRules.safeToday(rupees(3000), rupees(500), rupees(500), APRIL_1));
        assertEquals(0, BudgetRules.safeToday(rupees(3000), rupees(9000), 0, APRIL_1));
    }

    @Test
    void forecastContinuesAtTheSamePace() {
        assertEquals(rupees(3000), BudgetRules.forecast(rupees(1000), LocalDate.of(2027, 4, 10)));
        assertFalse(BudgetRules.canForecast(LocalDate.of(2027, 4, 6)));
        assertTrue(BudgetRules.canForecast(LocalDate.of(2027, 4, 7)));
    }

    @Test
    void goalsNeedAMonthlySaving() {
        assertEquals(rupees(600), BudgetRules.monthlySaving(new Goal(1, "x", rupees(1000), rupees(400), APRIL_1.plusDays(6)), APRIL_1));
        assertEquals(0, BudgetRules.monthlySaving(new Goal(1, "x", rupees(1000), rupees(1500), APRIL_1.plusDays(90)), APRIL_1));
        long yearly = BudgetRules.monthlySaving(new Goal(1, "x", rupees(12000), 0, APRIL_1.plusYears(1)), APRIL_1);
        assertTrue(yearly > rupees(990) && yearly < rupees(1010));
    }

    @Test
    void percentagesHandleZeroAndOverspending() {
        assertEquals(0, BudgetRules.percent(5, 0));
        assertEquals(-50, BudgetRules.savingsRate(1000, 1500));
    }

    @Test
    void moneyIsShownWithIndianCommas() {
        assertEquals("₹0", Web.rupees(0));
        assertEquals("₹999", Web.rupees(99900));
        assertEquals("₹1,23,456.50", Web.rupees(12345650));
        assertEquals("₹12,34,56,789", Web.rupees(12345678900L));
        assertEquals("-₹1,000.05", Web.rupees(-100005));
        assertEquals("99.5", Web.plain(9950));
        assertEquals("100", Web.plain(10000));
    }
}
