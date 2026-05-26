package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import components.SavedBuild;
import database.DatabaseManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BuildService {
    private static final Gson gson = new Gson();
    private static final Logger logger = LogManager.getLogger(BuildService.class);

    public List<SavedBuild> getAllSavedBuilds() {
        List<SavedBuild> builds = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM saved_builds ORDER BY created_at DESC")) {

            while (rs.next()) {
                // Магія Gson: розпаковуємо JSON назад у список рядків
                List<String> compNames = gson.fromJson(rs.getString("component_names"), new TypeToken<List<String>>(){}.getType());

                builds.add(new SavedBuild(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("total_price"),
                        rs.getInt("total_power"),
                        compNames
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return builds;
    }

    public void saveBuild(String name, double price, int power, List<String> compNames) {
        logger.info("Спроба зберегти нову збірку в БД: '{}' (Деталей: {})", name, compNames.size());
        String sql = "INSERT INTO saved_builds (name, total_price, total_power, component_names) VALUES (?, ?, ?, ?)";
        executeSaveOrUpdate(sql, name, price, power, compNames, null);
    }

    public void updateBuild(int id, String name, double price, int power, List<String> compNames) {
        logger.info("Оновлення існуючої збірки в БД (ID: {}). Нова назва: '{}'", id, name);
        String sql = "UPDATE saved_builds SET name=?, total_price=?, total_power=?, component_names=? WHERE id=?";
        executeSaveOrUpdate(sql, name, price, power, compNames, id);
    }

    public void deleteBuild(int id) {
        logger.warn("Користувач ініціював видалення збірки (ID: {})", id);
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM saved_builds WHERE id=?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Збірку (ID: {}) успішно видалено з БД.", id);
            } else {
                logger.warn("Спроба видалити збірку (ID: {}), але її не знайдено в БД!", id);
            }
        } catch (SQLException e) {
            logger.error("Критична помилка при видаленні збірки (ID: " + id + ")", e);
            e.printStackTrace(); }
    }

    private void executeSaveOrUpdate(String sql, String name, double price, int power, List<String> compNames, Integer id) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, price);
            pstmt.setInt(3, power);
            pstmt.setString(4, gson.toJson(compNames)); // Запаковуємо список у JSON
            if (id != null) pstmt.setInt(5, id);
            pstmt.executeUpdate();
            logger.info("Операцію з БД для '{}' виконано успішно.", name);
        } catch (SQLException e) {
            logger.error("Помилка виконання SQL-запиту для збереження/оновлення збірки", e);
            e.printStackTrace(); }
    }
}