package database;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DatabaseManagerTest {

    private static final String EXPECTED_URL = "jdbc:sqlite:pc_simulator.db";

    @Test
    void testGetConnection_Success() throws SQLException {
        try (MockedStatic<DriverManager> mockedDriverManager = mockStatic(DriverManager.class)) {
            Connection mockConnection = mock(Connection.class);
            mockedDriverManager.when(() -> DriverManager.getConnection(EXPECTED_URL))
                    .thenReturn(mockConnection);

            Connection connection = DatabaseManager.getConnection();

            assertNotNull(connection, "З'єднання не повинно бути null");
            assertEquals(mockConnection, connection, "Має повертатися замокане з'єднання");
            mockedDriverManager.verify(() -> DriverManager.getConnection(EXPECTED_URL), times(1));
        }
    }

    @Test
    void testInitializeDatabase_Success() throws SQLException {
        try (MockedStatic<DriverManager> mockedDriverManager = mockStatic(DriverManager.class)) {
            Connection mockConnection = mock(Connection.class);
            Statement mockStatement = mock(Statement.class);

            mockedDriverManager.when(() -> DriverManager.getConnection(EXPECTED_URL))
                    .thenReturn(mockConnection);
            when(mockConnection.createStatement()).thenReturn(mockStatement);

            DatabaseManager.initializeDatabase();
            verify(mockStatement, times(2)).execute(anyString());
            verify(mockStatement, times(1)).close();
            verify(mockConnection, times(1)).close();
        }
    }

    @Test
    void testInitializeDatabase_SqlExceptionHandled() {
        SQLException testException = new SQLException("Штучна помилка підключення для тесту");

        try (MockedStatic<DriverManager> mockedDriverManager = mockStatic(DriverManager.class)) {
            mockedDriverManager.when(() -> DriverManager.getConnection(anyString()))
                    .thenThrow(testException);
            assertDoesNotThrow(DatabaseManager::initializeDatabase,
                    "Метод initializeDatabase має перехоплювати SQLException і не кидати його далі");
        }
    }
}