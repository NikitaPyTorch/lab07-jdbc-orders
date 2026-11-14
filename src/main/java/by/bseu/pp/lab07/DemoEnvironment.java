package by.bseu.pp.lab07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
/** Готовое окружение: локальный файл, без отдельного сервера и ручного SQL. */
public final class DemoEnvironment {
    private DemoEnvironment() { }
    public static Database database() throws SQLException {
        try { Files.createDirectories(Path.of("data")); }
        catch (IOException ex) { throw new SQLException("Нельзя создать папку data", ex); }
        Database database = new Database("jdbc:h2:./data/lab07", "sa", "");
        DatabaseInitializer.initialize(database);
        return database;
    }
}
