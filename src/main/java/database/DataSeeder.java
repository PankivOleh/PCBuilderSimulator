package database;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DataSeeder {
    private static final Logger logger = LogManager.getLogger(DataSeeder.class);

    public void seedDataFromJson() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM components_catalog")) {
            if (rs.next() && rs.getInt(1) > 0) return; // База вже повна
        } catch (Exception e) { logger.error("Помилка БД", e); return; }

        logger.info("Універсальний імпорт JSON...");

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("components_data.json");
             InputStreamReader reader = new InputStreamReader(is)) {

            JsonArray jsonArray = JsonParser.parseReader(reader).getAsJsonArray();

            // Фінальний SQL
            String insertSQL = "INSERT INTO components_catalog (category, price, power_consumption, json_data) VALUES (?, ?, ?, ?)";

            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {

                for (JsonElement element : jsonArray) {
                    JsonObject obj = element.getAsJsonObject();

                    pstmt.setString(1, obj.get("category").getAsString());
                    pstmt.setDouble(2, obj.get("price").getAsDouble());
                    pstmt.setInt(3, obj.get("powerConsumption").getAsInt()); // Тепер співпадає з JSON
                    pstmt.setString(4, obj.toString());

                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                logger.info("Успішно імпортовано {} компонентів!", jsonArray.size());
            }
        } catch (Exception e) {
            logger.error("Помилка парсингу JSON", e);
        }
    }
}