package kharcha;

/** One row of the users table. Income and budget are in paise. */
public record User(int id, String name, String email, String passwordHash, long income, long budget) {
}
