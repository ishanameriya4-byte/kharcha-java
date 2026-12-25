package kharcha;

import java.time.LocalDateTime;

/** One expense, together with the name of its category. */
public record Expense(int id, int categoryId, String category, long amount, LocalDateTime time, String note, String paidBy) {
}
