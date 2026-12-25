package kharcha;

/** One row of the categories table. A limit of 0 means no limit. */
public record Category(int id, String name, long limit, String color) {
}
