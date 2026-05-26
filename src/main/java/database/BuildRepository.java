package database;

import logic.PcConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BuildRepository {
    private static final Logger logger = LogManager.getLogger(BuildRepository.class);

    // Зберігаємо нашу збірку в БД
    public boolean saveBuild(String buildName, PcConfiguration pc) {
        String insertSQL = "INSERT INTO saved_builds (name, total_price, total_power) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {

            pstmt.setString(1, buildName);
            pstmt.setDouble(2, pc.calculateTotalPrice());
            pstmt.setInt(3, pc.calculateTotalPowerConsumption());

            pstmt.executeUpdate();

            logger.info("Збірку '{}' успішно збережено в БД!", buildName);
            return true;

        } catch (SQLException e) {
            logger.error("Помилка при збереженні збірки: " + buildName, e);
            return false;
        }
    }
}