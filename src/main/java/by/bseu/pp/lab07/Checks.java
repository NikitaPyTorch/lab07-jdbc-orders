package by.bseu.pp.lab07;

import java.time.LocalDate;
/** Готовые проверки аргументов. Сохраняйте вызовы перед TODO. */
public final class Checks {
    private Checks() { }
    public static void id(long id) {
        if (id <= 0) throw new IllegalArgumentException("id должен быть > 0");
    }
    public static void values(String description, double amount) {
        if (description == null || description.isBlank() || description.length() > 200)
            throw new IllegalArgumentException("description: непустой текст до 200 символов");
        if (!Double.isFinite(amount) || amount < 0)
            throw new IllegalArgumentException("amount: конечное число >= 0");
    }
    public static void order(long customerId, LocalDate date, String description, double amount) {
        id(customerId);
        if (date == null) throw new IllegalArgumentException("date не задана");
        values(description, amount);
    }
}
