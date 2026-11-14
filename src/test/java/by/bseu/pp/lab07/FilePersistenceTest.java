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


class FilePersistenceTest {
    @TempDir Path dir;
    @Test void persistsAcrossIndependentProviders() throws SQLException {
        String url="jdbc:h2:"+dir.resolve("store").toAbsolutePath();Database a=new Database(url,"sa","");
        DatabaseInitializer.initialize(a);Order created=new JdbcOrderDao(a).create(1,LocalDate.of(2026,9,5),"Остаётся в файле",75);
        Database b=new Database(url,"sa","");DatabaseInitializer.initialize(b);
        Order loaded=new JdbcOrderDao(b).findById(created.getId()).orElseThrow();
        assertEquals("Остаётся в файле",loaded.getDescription());assertEquals(75,loaded.getTotalAmount());
    }
}
