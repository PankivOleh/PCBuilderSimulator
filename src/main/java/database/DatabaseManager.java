package database;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);
    private static final String URL = "jdbc:sqlite:pc_simulator.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            String createConfigTable = """
                    CREATE TABLE IF NOT EXISTS saved_builds (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        total_price REAL,
                        total_power INTEGER,
                        component_names TEXT NOT NULL,
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    );
                    """;
            // ФІНАЛЬНА ВЕРСІЯ: Мінімум колонок. Все унікальне лежить у колонці `json_data`
            String createCatalogTable = """
                    CREATE TABLE IF NOT EXISTS components_catalog (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        category TEXT NOT NULL,
                        price REAL,
                        power_consumption INTEGER,
                        json_data TEXT NOT NULL
                    );
                    """;

            stmt.execute(createConfigTable);
            stmt.execute(createCatalogTable);
            logger.info("База даних ідеально ініціалізована.");

        } catch (SQLException e) {
            logger.error("Критична помилка при ініціалізації БД", e);
        }
    }
}