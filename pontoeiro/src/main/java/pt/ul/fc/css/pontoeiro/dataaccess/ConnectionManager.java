package pt.ul.fc.css.pontoeiro.dataaccess;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionManager {

  private static final Properties PROPS = new Properties();

  static {
    try (InputStream in = ConnectionManager.class.getResourceAsStream("/application.properties")) {
      PROPS.load(in);
    } catch (IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private ConnectionManager() {}

  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(
        get("spring.datasource.url"),
        get("spring.datasource.username"),
        get("spring.datasource.password"));
  }

  // as variaveis de ambiente (e.g., SPRING_DATASOURCE_URL) tem prioridade
  private static String get(String key) {
    String env = System.getenv(key.toUpperCase().replace('.', '_'));
    return env != null ? env : PROPS.getProperty(key);
  }
}
