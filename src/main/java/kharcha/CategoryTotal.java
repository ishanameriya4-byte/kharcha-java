package kharcha;

/** How much was spent in one category in a month. */
public record CategoryTotal(String name, String color, long limit, long spent) {
}
