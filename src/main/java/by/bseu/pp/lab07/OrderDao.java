package by.bseu.pp.lab07;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
/** Контракт доступа к заказам. Все списки отсортированы по id по возрастанию. */
public interface OrderDao {
    Order create(long customerId, LocalDate date, String description, double amount) throws SQLException;
    Optional<Order> findById(long id) throws SQLException;
    List<Order> findAll() throws SQLException;
    boolean update(long id, String description, double amount) throws SQLException;
    boolean deleteById(long id) throws SQLException;
    List<Order> findByCustomer(long customerId) throws SQLException;
    List<OrderDetails> findAllDetails() throws SQLException;
}
