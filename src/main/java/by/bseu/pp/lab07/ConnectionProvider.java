package by.bseu.pp.lab07;

import java.sql.Connection;
import java.sql.SQLException;
/** Каждый вызов открывает новое соединение. Вызывающий код обязан закрыть его. */
@FunctionalInterface
public interface ConnectionProvider {
    Connection openConnection() throws SQLException;
}
