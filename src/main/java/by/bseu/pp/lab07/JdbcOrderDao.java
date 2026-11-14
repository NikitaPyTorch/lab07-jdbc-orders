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
        // TODO 2: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 2");
    }
    /** TODO 3. INSERT с параметрами; получить identity через RETURN_GENERATED_KEYS.
     * Закрыть Connection, PreparedStatement и ResultSet ключей. */
    @Override public Order create(long customerId, LocalDate date, String description, double amount)
            throws SQLException {
        Checks.order(customerId, date, description, amount);
        // TODO 3: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 3");
    }
    /** TODO 4. SELECT WHERE id = ?; пустой Optional при отсутствии. Используйте mapRow. */
    @Override public Optional<Order> findById(long id) throws SQLException {
        Checks.id(id);
        // TODO 4: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 4");
    }
    /** TODO 5. Все заказы ORDER BY id. Используйте while(rs.next()) и mapRow. */
    @Override public List<Order> findAll() throws SQLException {
        // TODO 5: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 5");
    }
    /** TODO 6. Меняются только description и total_amount. true при обновлении одной строки. */
    @Override public boolean update(long id, String description, double amount) throws SQLException {
        Checks.id(id); Checks.values(description, amount);
        // TODO 6: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 6");
    }
    /** TODO 7. DELETE WHERE id = ?; false при отсутствии. Не трогать другие заказы и клиентов. */
    @Override public boolean deleteById(long id) throws SQLException {
        Checks.id(id);
        // TODO 7: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 7");
    }
    /** TODO 8. SELECT WHERE customer_id = ? ORDER BY id. Пустой список при отсутствии. */
    @Override public List<Order> findByCustomer(long customerId) throws SQLException {
        Checks.id(customerId);
        // TODO 8: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 8");
    }
    /** TODO 9. Один INNER JOIN orders и customers. Псевдоним имени: customer_name.
     * Вернуть OrderDetails по возрастанию id; не выполнять запрос клиента для каждого заказа. */
    @Override public List<OrderDetails> findAllDetails() throws SQLException {
        // TODO 9: реализуйте по методическим указаниям.
        throw new UnsupportedOperationException("TODO 9");
    }
}
