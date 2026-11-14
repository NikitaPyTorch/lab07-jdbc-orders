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


abstract class DbTestSupport {
    Database database;
    Connection keeper;
    JdbcOrderDao dao;
    final LocalDate day = LocalDate.of(2026,9,1);
    @BeforeEach void setupDatabase() throws SQLException {
        String url="jdbc:h2:mem:lab07_"+UUID.randomUUID();
        database=new Database(url,"sa","");
        keeper=DriverManager.getConnection(url,"sa","");
        DatabaseInitializer.initialize(database);
        dao=new JdbcOrderDao(database);
    }
    @AfterEach void closeDatabase() throws SQLException { if(keeper!=null)keeper.close(); }
    long rawOrder(long customer,String description,double amount) throws SQLException {
        try(PreparedStatement ps=keeper.prepareStatement(
                "INSERT INTO orders(customer_id,order_date,description,total_amount) VALUES(?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1,customer);ps.setObject(2,day);ps.setString(3,description);ps.setDouble(4,amount);
            ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){rs.next();return rs.getLong(1);}
        }
    }
    int count(String table) throws SQLException {
        // Имя задаётся только внутри теста, не является внешним вводом.
        try(Statement st=keeper.createStatement();ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM "+table)) {
            rs.next();return rs.getInt(1);
        }
    }
    void expectOrder(Order o,long id,long customer,String description,double amount) {
        assertEquals(id,o.getId());assertEquals(customer,o.getCustomerId());assertEquals(day,o.getOrderDate());
        assertEquals(description,o.getDescription());assertEquals(amount,o.getTotalAmount(),1e-9);
    }
}
