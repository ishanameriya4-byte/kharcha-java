package kharcha;

import java.time.LocalDate;

/** One row of the goals table. */
public record Goal(int id, String title, long target, long saved, LocalDate deadline) {
    public long left() {
        return Math.max(0, target - saved);
    }
}
