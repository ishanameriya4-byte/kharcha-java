package kharcha;

import java.time.LocalDate;

/** One row of the investments table. The user types in the current value. */
public record Investment(int id, String type, String name, long paid, long value, LocalDate valueDate) {
}
