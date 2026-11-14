package by.bseu.pp.lab07;

import java.sql.SQLException;
/** Готовый запуск: только чтение ранее сохранённых заказов. */
public final class ShowOrders {
    private ShowOrders() { }
    public static void main(String[] args) {
        try {
            OrderDao dao = new JdbcOrderDao(DemoEnvironment.database());
            for (OrderDetails row : dao.findAllDetails()) {
                System.out.println(row.getId() + " | " + row.getCustomerName() + " | "
                        + row.getDescription() + " | " + row.getTotalAmount());
            }
            System.out.println("Всего заказов: " + dao.findAll().size());
        } catch (SQLException ex) { System.out.println("Ошибка БД: " + ex.getMessage()); }
    }
}
