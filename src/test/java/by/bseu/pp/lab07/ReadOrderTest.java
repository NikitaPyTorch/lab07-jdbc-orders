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


class ReadOrderTest extends DbTestSupport {
    @Test void mapsRowInsertedOutsideDao() throws SQLException {
        long id=rawOrder(2,"Кириллица",123.125);expectOrder(dao.findById(id).orElseThrow(),id,2,"Кириллица",123.125);
    }
    @Test void missingIsEmptyOptional() throws SQLException {assertTrue(dao.findById(999).isEmpty());}
    @Test void emptyTableIsEmptyList() throws SQLException {assertNotNull(dao.findAll());assertTrue(dao.findAll().isEmpty());}
    @Test void findAllKeepsAllRecordsAndOrder() throws SQLException {
        long a=rawOrder(1,"A",1),b=rawOrder(2,"B",2),c=rawOrder(1,"A",1);
        List<Order> rows=dao.findAll();assertEquals(List.of(a,b,c),rows.stream().map(Order::getId).toList());
        expectOrder(rows.get(1),b,2,"B",2);
    }
    @Test void noSharedCachedList() throws SQLException {
        rawOrder(1,"A",1);List<Order> first=dao.findAll();rawOrder(1,"B",2);
        assertEquals(1,first.size());assertEquals(2,dao.findAll().size());
    }
    @ParameterizedTest @ValueSource(longs={0,-7})
    void invalidId(long id) {assertThrows(IllegalArgumentException.class,()->dao.findById(id));}
    @Test void reflectsSqlUpdate() throws SQLException {
        long id=rawOrder(1,"Before",1);try(PreparedStatement ps=keeper.prepareStatement("UPDATE orders SET description=? WHERE id=?")) {
            ps.setString(1,"After");ps.setLong(2,id);ps.executeUpdate();
        }
        assertEquals("After",dao.findById(id).orElseThrow().getDescription());
    }
}
