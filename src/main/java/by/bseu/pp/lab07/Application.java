package by.bseu.pp.lab07;

import java.sql.SQLException;
import java.time.LocalDate;
/** Готовая CRUD-демонстрация. В конце удаляет только два созданных ею заказа. */
public final class Application {
    private Application() { }
    public static void main(String[] args) {
        try {
            OrderDao dao = new JdbcOrderDao(DemoEnvironment.database());
            int before = dao.findAll().size();
            System.out.println("Заказов до демонстрации: " + before);
            Order first = dao.create(1, LocalDate.of(2026, 9, 1), "Офисные товары", 1200);
            Order second = dao.create(2, LocalDate.of(2026, 9, 2), "Оборудование", 500);
            System.out.println("Созданы заказы: " + first.getId() + ", " + second.getId());
            System.out.println("Найден первый: " + dao.findById(first.getId()).isPresent());
            System.out.println("Обновлён первый: " + dao.update(first.getId(), "Офисные товары и доставка", 1250));
            System.out.println("Новая сумма первого: " + dao.findById(first.getId()).orElseThrow().getTotalAmount());
            System.out.println("Заказы клиента 1: " + dao.findByCustomer(1).size());
            for (OrderDetails row : dao.findAllDetails()) {
                System.out.println(row.getId() + " | " + row.getCustomerName() + " | "
                        + row.getOrderDate() + " | " + row.getDescription() + " | " + row.getTotalAmount());
            }
            try { dao.create(999, LocalDate.of(2026,9,3), "Несуществующий клиент", 10); }
            catch (SQLException ex) { System.out.println("Ожидаемый отказ FK, SQLState: " + ex.getSQLState()); }
            System.out.println("Удалён второй: " + dao.deleteById(second.getId()));
            System.out.println("Повторное удаление второго: " + dao.deleteById(second.getId()));
            dao.deleteById(first.getId());
            System.out.println("Заказов после демонстрации: " + dao.findAll().size());
        } catch (SQLException ex) {
            System.out.println("Ошибка БД: " + ex.getMessage() + "; SQLState=" + ex.getSQLState());
        }
    }
}
