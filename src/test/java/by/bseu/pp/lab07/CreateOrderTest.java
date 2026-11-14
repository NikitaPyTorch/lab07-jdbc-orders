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


class CreateOrderTest extends DbTestSupport {
    @Test void createsMapsAndPersists() throws SQLException {
        Order o=dao.create(2,day,"Поставка",120.5);assertTrue(o.getId()>0);
        expectOrder(o,o.getId(),2,"Поставка",120.5);
        try(PreparedStatement ps=keeper.prepareStatement("SELECT * FROM orders WHERE id=?")) {
            ps.setLong(1,o.getId());try(ResultSet rs=ps.executeQuery()) {
                assertTrue(rs.next());assertEquals(2,rs.getLong("customer_id"));assertEquals(120.5,rs.getDouble("total_amount"));
                assertEquals("Поставка",rs.getString("description"));
            }
        }
    }
    @Test void generatesDifferentIds() throws SQLException {
        Order a=dao.create(1,day,"A",1),b=dao.create(1,day,"B",2);assertNotEquals(a.getId(),b.getId());assertEquals(2,count("orders"));
    }
    @Test void zeroAmountAllowed() throws SQLException {assertEquals(0,dao.create(1,day,"Бесплатно",0).getTotalAmount());}
    @Test void apostrophesAndSqlTextAreData() throws SQLException {
        String text="O'Reilly'); DELETE FROM customers; --";
        Order o=dao.create(1,day,text,1);assertEquals(text,dao.findById(o.getId()).orElseThrow().getDescription());assertEquals(3,count("customers"));
    }
    @Test void missingCustomerRejectedByForeignKey() throws SQLException {
        assertThrows(SQLException.class,()->dao.create(999,day,"Нет клиента",1));assertEquals(0,count("orders"));
    }
    @ParameterizedTest @ValueSource(longs={0,-1})
    void invalidCustomer(long id) {assertThrows(IllegalArgumentException.class,()->dao.create(id,day,"A",1));}
    @ParameterizedTest @ValueSource(doubles={-1,Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY})
    void invalidAmount(double amount) {assertThrows(IllegalArgumentException.class,()->dao.create(1,day,"A",amount));}
    @ParameterizedTest @ValueSource(strings={""," ","\t"})
    void blankDescription(String text) {assertThrows(IllegalArgumentException.class,()->dao.create(1,day,text,1));}
    @Test void nullDate() {assertThrows(IllegalArgumentException.class,()->dao.create(1,null,"A",1));}
    @Test void nullOrTooLongDescription() {
        assertThrows(IllegalArgumentException.class,()->dao.create(1,day,null,1));
        assertThrows(IllegalArgumentException.class,()->dao.create(1,day,"a".repeat(201),1));
    }
    @Test void preservesSpacesAndTwoHundredChars() throws SQLException {
        String text=" "+"a".repeat(198)+" ";Order o=dao.create(1,day,text,1);
        assertEquals(text,dao.findById(o.getId()).orElseThrow().getDescription());
    }
}
