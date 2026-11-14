package by.bseu.pp.lab07;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class RelationsTest extends DbTestSupport {
    @Test void selectsOnlyCustomerOrdersInIdOrder() throws SQLException {
        long a=rawOrder(1,"A",10);rawOrder(2,"B",20);long c=rawOrder(1,"C",30);
        assertEquals(List.of(a,c),dao.findByCustomer(1).stream().map(Order::getId).toList());
    }
    @Test void customerWithoutOrdersAndUnknownCustomerEmpty() throws SQLException {
        rawOrder(1,"A",10);assertTrue(dao.findByCustomer(3).isEmpty());assertTrue(dao.findByCustomer(999).isEmpty());
    }
    @Test void joinContainsRightNamesAndFields() throws SQLException {
        long a=rawOrder(2,"Оборудование",500),b=rawOrder(1,"Офис",40);
        List<OrderDetails> result=dao.findAllDetails();assertEquals(2,result.size());
        OrderDetails first=result.get(0);assertEquals(a,first.getId());assertEquals("Бета",first.getCustomerName());
        assertEquals(day,first.getOrderDate());assertEquals("Оборудование",first.getDescription());assertEquals(500,first.getTotalAmount());
        assertEquals(b,result.get(1).getId());assertEquals("Альфа",result.get(1).getCustomerName());
    }
    @Test void joinReadsNameFromDatabase() throws SQLException {
        rawOrder(1,"A",10);try(PreparedStatement ps=keeper.prepareStatement("UPDATE customers SET name=? WHERE id=1")) {
            ps.setString(1,"Новое имя");ps.executeUpdate();
        }
        assertEquals("Новое имя",dao.findAllDetails().get(0).getCustomerName());
    }
    @Test void emptyJoinIsEmpty() throws SQLException {assertTrue(dao.findAllDetails().isEmpty());}
    @Test void foreignKeyAlsoProtectsCustomerDeletion() throws SQLException {
        rawOrder(1,"A",10);assertThrows(SQLException.class,()->{try(PreparedStatement ps=keeper.prepareStatement("DELETE FROM customers WHERE id=?")){ps.setLong(1,1);ps.executeUpdate();}});
        assertTrue(dao.findByCustomer(1).size()==1);
    }
    @Test void invalidCustomerId() {assertThrows(IllegalArgumentException.class,()->dao.findByCustomer(0));}
}
