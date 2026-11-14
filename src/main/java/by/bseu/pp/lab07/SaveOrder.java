package by.bseu.pp.lab07;

import java.sql.SQLException;
import java.time.LocalDate;
/** Готовый запуск: создаёт один заказ и оставляет его в файловой БД. */
public final class SaveOrder {
    private SaveOrder() { }
    public static void main(String[] args) {
        try {
            OrderDao dao = new JdbcOrderDao(DemoEnvironment.database());
            Order order = dao.create(1, LocalDate.of(2026,9,5), "Проверка сохранения", 75);
            System.out.println("Сохранён заказ: " + order.getId());
            System.out.println("Теперь отдельно запустите ShowOrders.main");
        } catch (SQLException ex) { System.out.println("Ошибка БД: " + ex.getMessage()); }
    }
}
