package by.bseu.pp.lab07;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public final class JdbcOrderDao implements OrderDao {
    private final ConnectionProvider provider;
    public JdbcOrderDao(ConnectionProvider provider) {
        if (provider == null) throw new IllegalArgumentException("provider не задан");
        this.provider = provider;
    }
    /** TODO 2. Только mapping текущей строки; next() и close() здесь не нужны. */
    private Order mapRow(ResultSet rs) throws SQLException {
        return new Order(rs.getLong("id"), rs.getLong("customer_id"),
                rs.getObject("order_date", LocalDate.class),
                rs.getString("description"), rs.getDouble("total_amount"));
    }
    /** TODO 3. INSERT с параметрами; получить identity через RETURN_GENERATED_KEYS.
     * Закрыть Connection, PreparedStatement и ResultSet ключей. */
    @Override public Order create(long customerId, LocalDate date, String description, double amount)
            throws SQLException {
        Checks.order(customerId, date, description, amount);
        String sql = "INSERT INTO orders (customer_id, order_date, description, total_amount) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, customerId);
            statement.setObject(2, date);
            statement.setString(3, description);
            statement.setDouble(4, amount);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Заказ не был создан");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("База данных не вернула id заказа");
                }
                return new Order(keys.getLong(1), customerId, date, description, amount);
            }
        }
    }
    /** TODO 4. SELECT WHERE id = ?; пустой Optional при отсутствии. Используйте mapRow. */
    @Override public Optional<Order> findById(long id) throws SQLException {
        Checks.id(id);
        String sql = "SELECT id, customer_id, order_date, description, total_amount FROM orders WHERE id = ?";
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }
    /** TODO 5. Все заказы ORDER BY id. Используйте while(rs.next()) и mapRow. */
    @Override public List<Order> findAll() throws SQLException {
        String sql = "SELECT id, customer_id, order_date, description, total_amount FROM orders ORDER BY id";
        List<Order> orders = new ArrayList<>();
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        }
        return orders;
    }
    /** TODO 6. Меняются только description и total_amount. true при обновлении одной строки. */
    @Override public boolean update(long id, String description, double amount) throws SQLException {
        Checks.id(id); Checks.values(description, amount);
        String sql = "UPDATE orders SET description = ?, total_amount = ? WHERE id = ?";
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, description);
            statement.setDouble(2, amount);
            statement.setLong(3, id);
            return statement.executeUpdate() == 1;
        }
    }
    /** TODO 7. DELETE WHERE id = ?; false при отсутствии. Не трогать другие заказы и клиентов. */
    @Override public boolean deleteById(long id) throws SQLException {
        Checks.id(id);
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }
    /** TODO 8. SELECT WHERE customer_id = ? ORDER BY id. Пустой список при отсутствии. */
    @Override public List<Order> findByCustomer(long customerId) throws SQLException {
        Checks.id(customerId);
        String sql = "SELECT id, customer_id, order_date, description, total_amount "
                + "FROM orders WHERE customer_id = ? ORDER BY id";
        List<Order> orders = new ArrayList<>();
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        }
        return orders;
    }
    /** TODO 9. Один INNER JOIN orders и customers. Псевдоним имени: customer_name.
     * Вернуть OrderDetails по возрастанию id; не выполнять запрос клиента для каждого заказа. */
    @Override public List<OrderDetails> findAllDetails() throws SQLException {
        String sql = "SELECT o.id, c.name AS customer_name, o.order_date, o.description, o.total_amount "
                + "FROM orders o INNER JOIN customers c ON c.id = o.customer_id ORDER BY o.id";
        List<OrderDetails> details = new ArrayList<>();
        try (Connection connection = provider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                details.add(new OrderDetails(rs.getLong("id"), rs.getString("customer_name"),
                        rs.getObject("order_date", LocalDate.class),
                        rs.getString("description"), rs.getDouble("total_amount")));
            }
        }
        return details;
    }
}
