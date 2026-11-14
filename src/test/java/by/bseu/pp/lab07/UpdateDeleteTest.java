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


class UpdateDeleteTest extends DbTestSupport {
    @Test void changesOnlyTargetDescriptionAndAmount() throws SQLException {
        long a=rawOrder(1,"A",10),b=rawOrder(2,"B",20);
        assertTrue(dao.update(a,"Доставка",30));
        expectOrder(dao.findById(a).orElseThrow(),a,1,"Доставка",30);expectOrder(dao.findById(b).orElseThrow(),b,2,"B",20);
    }
    @Test void missingUpdateFalse() throws SQLException {assertFalse(dao.update(999,"A",1));assertEquals(0,count("orders"));}
    @Test void zeroUpdateAndSqlText() throws SQLException {
        long id=rawOrder(1,"A",10);String text="x', total_amount=999 --";
        assertTrue(dao.update(id,text,0));assertEquals(text,dao.findById(id).orElseThrow().getDescription());assertEquals(0,dao.findById(id).orElseThrow().getTotalAmount());
    }
    @Test void invalidUpdateLeavesRow() throws SQLException {
        long id=rawOrder(1,"A",10);assertThrows(IllegalArgumentException.class,()->dao.update(id,"",-1));
        expectOrder(dao.findById(id).orElseThrow(),id,1,"A",10);
    }
    @ParameterizedTest @ValueSource(longs={0,-5})
    void invalidIds(long id) {assertThrows(IllegalArgumentException.class,()->dao.update(id,"A",1));assertThrows(IllegalArgumentException.class,()->dao.deleteById(id));}
    @Test void deleteOnlyTargetAndKeepCustomers() throws SQLException {
        long a=rawOrder(1,"A",10),b=rawOrder(2,"B",20);assertTrue(dao.deleteById(a));
        assertTrue(dao.findById(a).isEmpty());assertTrue(dao.findById(b).isPresent());assertEquals(3,count("customers"));
    }
    @Test void repeatedDeleteFalse() throws SQLException {long id=rawOrder(1,"A",10);assertTrue(dao.deleteById(id));assertFalse(dao.deleteById(id));}
    @Test void missingDeleteFalse() throws SQLException {assertFalse(dao.deleteById(999));}
}
