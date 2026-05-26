package service;

import com.google.gson.Gson;
import components.*;
import database.DatabaseManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CatalogService {
    private static final Logger logger = LogManager.getLogger(CatalogService.class);
    private static final Gson gson = new Gson(); // Універсальний маппер

    private List<ComputerComponent> executeQuery(String query, Object... params) {
        List<ComputerComponent> components = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    components.add(mapResultSetToComponent(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Помилка при отриманні компонентів з БД.", e);
        }
        return components;
    }

    public List<ComputerComponent> getAllComponentsSortedByPrice(boolean ascending) {
        return executeQuery("SELECT * FROM components_catalog ORDER BY price " + (ascending ? "ASC" : "DESC"));
    }

    public List<ComputerComponent> findComponentsByCategory(String category) {
        return executeQuery("SELECT * FROM components_catalog WHERE category = ?", category);
    }

    private ComputerComponent mapResultSetToComponent(ResultSet rs) throws SQLException {
        String category = rs.getString("category");
        String jsonData = rs.getString("json_data");

        // Gson розкладе JSON-рядок у всі поля для КОЖНОГО з існуючих класів
        return switch (category.toUpperCase()) {
            case "PROCESSOR" -> gson.fromJson(jsonData, Processor.class);
            case "CPU" -> gson.fromJson(jsonData, Processor.class);
            case "GRAPHICS_CARD" -> gson.fromJson(jsonData, GraphicsCard.class);
            case "MOTHERBOARD" -> gson.fromJson(jsonData, Motherboard.class);
            case "POWER_SUPPLY" -> gson.fromJson(jsonData, PowerSupply.class);
            case "RAM" -> gson.fromJson(jsonData, RAM.class);
            case "MEMORY" -> gson.fromJson(jsonData, RAM.class);
            case "STORAGE" -> gson.fromJson(jsonData, Storage.class);
            case "CPU_COOLER" -> gson.fromJson(jsonData, CpuCooler.class);
            case "CASE" -> gson.fromJson(jsonData, PcCase.class);
            default -> throw new IllegalArgumentException("Невідома категорія компонента в БД: " + category);
        };
    }
}