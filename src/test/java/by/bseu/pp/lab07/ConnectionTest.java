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


class ConnectionTest extends DbTestSupport {
    @Test void opensSeparateLiveConnections() throws SQLException {
        try(Connection a=database.openConnection();Connection b=database.openConnection()) {
            assertNotSame(a,b);assertFalse(a.isClosed());assertTrue(a.getAutoCommit());
            a.close();assertFalse(b.isClosed());
        }
    }
    @Test void unknownDriverIsSQLException() {assertThrows(SQLException.class,()->new Database("jdbc:missing:test","sa","").openConnection());}
    @Test void canUseAfterAnotherConnectionClosed() throws SQLException {
        try(Connection c=database.openConnection()){assertTrue(c.isValid(1));}
        try(Connection c=database.openConnection()){assertTrue(c.isValid(1));}
    }
    @Test void initializerKeepsExistingOrders() throws SQLException {
        rawOrder(1,"Сохранить",10);DatabaseInitializer.initialize(database);assertEquals(1,count("orders"));assertEquals(3,count("customers"));
    }
    @Test void differentMemoryDatabasesAreIsolated() throws SQLException {
        Database other=new Database("jdbc:h2:mem:other_"+UUID.randomUUID(),"sa","");
        try(Connection kept=other.openConnection()) {
            DatabaseInitializer.initialize(other);rawOrder(1,"Только здесь",10);
            assertTrue(new JdbcOrderDao(other).findAll().isEmpty());
        }
    }
}
