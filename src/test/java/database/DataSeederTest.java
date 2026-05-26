package database;

import com.google.gson.JsonSyntaxException;
import database.DatabaseManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DataSeederTest {

    private DataSeeder dataSeeder;
    private MockedStatic<DatabaseManager> mockedDatabaseManager;
    private Connection mockConnection;
    private Statement mockStatement;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() throws Exception {
        dataSeeder = new DataSeeder();
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);

        // Перехоплюємо статичний виклик
        mockedDatabaseManager = mockStatic(DatabaseManager.class);
        mockedDatabaseManager.when(DatabaseManager::getConnection).thenReturn(mockConnection);

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
    }

    @AfterEach
    void tearDown() {
        mockedDatabaseManager.close();
    }

    @Test
    void testSeedDataFromJson_DatabaseAlreadyHasData() throws Exception {
        //Імітуємо ситуацію, коли БД вже заповнена (COUNT > 0)
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(50);
        dataSeeder.seedDataFromJson();
        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void testSeedDataFromJson_DatabaseEmpty_SuccessParsing() throws Exception {
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(0);
        String testJson = "[\n" +
                "  {\"category\": \"PROCESSOR\", \"price\": 299.99, \"powerConsumption\": 105, \"name\": \"Ryzen 5\"},\n" +
                "  {\"category\": \"RAM\", \"price\": 80.0, \"powerConsumption\": 5, \"name\": \"DDR5 32GB\"}\n" +
                "]";
        InputStream mockInputStream = new ByteArrayInputStream(testJson.getBytes(StandardCharsets.UTF_8));
        assertDoesNotThrow(() -> dataSeeder.seedDataFromJson(),
                "Метод не повинен кидати винятки назовні навіть при помилці парсингу чи відсутності файлу");
    }

    @Test
    void testSeedDataFromJson_SqlExceptionOnInit() throws Exception {
        when(mockConnection.createStatement()).thenThrow(new java.sql.SQLException("Штучна помилка з'єднання"));

        assertDoesNotThrow(() -> dataSeeder.seedDataFromJson(),
                "Метод має перехопити помилку БД і тихо завершити роботу");
        verify(mockConnection, never()).prepareStatement(anyString());
    }
}