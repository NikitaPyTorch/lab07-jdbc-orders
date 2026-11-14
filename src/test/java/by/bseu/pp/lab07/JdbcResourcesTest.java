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


class JdbcResourcesTest extends DbTestSupport {
    @Test void closesCreateIncludingGeneratedKeys() throws SQLException {
        JdbcTrace trace=new JdbcTrace(database);Order order=new JdbcOrderDao(trace).create(1,day,"A",1);
        assertTrue(order.getId()>0);trace.assertClosed();assertEquals(0,trace.plainStatements);
        assertTrue(trace.sql.stream().anyMatch(s->s.contains("?")));
    }
    @Test void closesAllReadMethodsAndJoinUsesOneQuery() throws SQLException {
        long id=rawOrder(1,"A",10);JdbcTrace trace=new JdbcTrace(database);JdbcOrderDao t=new JdbcOrderDao(trace);
        t.findById(id);t.findAll();t.findByCustomer(1);int before=trace.sql.size();t.findAllDetails();
        assertEquals(1,trace.sql.size()-before,"JOIN должен быть одним запросом");
        assertTrue(trace.sql.get(before).toUpperCase(Locale.ROOT).contains("JOIN"));
        trace.assertClosed();assertEquals(0,trace.plainStatements);assertEquals(4,trace.opens);
    }
    @Test void closesUpdateDeleteAndMissingRead() throws SQLException {
        long id=rawOrder(1,"A",1);JdbcTrace trace=new JdbcTrace(database);JdbcOrderDao t=new JdbcOrderDao(trace);
        t.update(id,"B",2);t.deleteById(id);t.findById(id);trace.assertClosed();assertEquals(0,trace.plainStatements);
    }
    @Test void closesAfterForeignKeyViolation() throws SQLException {
        JdbcTrace trace=new JdbcTrace(database);assertThrows(SQLException.class,()->new JdbcOrderDao(trace).create(999,day,"A",1));
        trace.assertClosed();
    }
    @Test void closesAfterExecuteFailure() throws SQLException {
        JdbcTrace trace=new JdbcTrace(database);trace.failExecute=true;
        assertThrows(SQLException.class,()->new JdbcOrderDao(trace).findAll());trace.assertClosed();
    }
    @Test void closesAfterMappingFailure() throws SQLException {
        long id=rawOrder(1,"A",1);JdbcTrace trace=new JdbcTrace(database);trace.failMapping=true;
        assertThrows(SQLException.class,()->new JdbcOrderDao(trace).findById(id));trace.assertClosed();
    }
    @Test void invalidArgumentsDoNotOpenConnection() throws SQLException {
        JdbcTrace trace=new JdbcTrace(database);JdbcOrderDao t=new JdbcOrderDao(trace);
        assertThrows(IllegalArgumentException.class,()->t.create(0,day,"A",1));
        assertThrows(IllegalArgumentException.class,()->t.update(1,"",1));
        assertThrows(IllegalArgumentException.class,()->t.deleteById(0));assertEquals(0,trace.opens);
    }
}
