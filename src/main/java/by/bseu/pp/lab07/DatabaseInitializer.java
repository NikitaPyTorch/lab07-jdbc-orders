package by.bseu.pp.lab07;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
/** Готовая схема и начальные клиенты. Заказы при повторном запуске не удаляются. */
public final class DatabaseInitializer {
    private DatabaseInitializer() { }
    public static void initialize(ConnectionProvider provider) throws SQLException {
        try (Connection connection = provider.openConnection(); Statement statement = connection.createStatement()) {
            for (String resource : new String[]{"schema.sql", "customers.sql"}) {
                for (String sql : load(resource).split(";")) {
                    if (!sql.isBlank()) statement.execute(sql);
                }
            }
        }
    }
    private static String load(String name) throws SQLException {
        try (InputStream stream = DatabaseInitializer.class.getResourceAsStream("/" + name)) {
            if (stream == null) throw new SQLException("Не найден ресурс " + name);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) { throw new SQLException("Не удалось прочитать " + name, ex); }
    }
}
