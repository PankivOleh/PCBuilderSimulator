package database;
import logic.PcConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class BuildRepositoryTest {

    private BuildRepository buildRepository;
    private PcConfiguration mockConfig;
    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private MockedStatic<DatabaseManager> mockedDatabaseManager;

    @BeforeEach
    void setUp() throws SQLException {
        // Ініціалізуємо репозиторій
        buildRepository = new BuildRepository();

        // Створюємо заглушки для об'єктів
        mockConfig = mock(PcConfiguration.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);

        // Налаштовуємо поведінку конфігурації
        when(mockConfig.calculateTotalPrice()).thenReturn(1450.50);
        when(mockConfig.calculateTotalPowerConsumption()).thenReturn(550);

        // Перехоплюємо статичний виклик DatabaseManager
        mockedDatabaseManager = mockStatic(DatabaseManager.class);
    }

    @AfterEach
    void tearDown() {
        // закриваємо статичний мок після кожного тесту, щоб не зламати інші тести
        mockedDatabaseManager.close();
    }

    @Test
    void testSaveBuild_Success() throws SQLException {
        //налаштовуємо успішне підключення та виконання SQL
        when(DatabaseManager.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1); // 1 рядок змінено

        boolean result = buildRepository.saveBuild("Моя ігрова збірка", mockConfig);

        assertTrue(result, "Метод має повернути true при успішному збереженні в БД");

        // Перевіряємо, чи правильні дані були вставлені в PreparedStatement
        verify(mockPreparedStatement).setString(1, "Моя ігрова збірка");
        verify(mockPreparedStatement).setDouble(2, 1450.50);
        verify(mockPreparedStatement).setInt(3, 550);
        verify(mockPreparedStatement).executeUpdate(); // Перевіряємо, чи метод був викликаний
    }

    @Test
    void testSaveBuild_SqlExceptionOnConnection() throws SQLException {
       //імітуємо помилку БД
        when(DatabaseManager.getConnection()).thenThrow(new SQLException("Помилка підключення до БД"));
        boolean result = buildRepository.saveBuild("Помилкова збірка", mockConfig);

        assertFalse(result, "Метод має повернути false, якщо сталася SQLException");
    }

    @Test
    void testSaveBuild_SqlExceptionOnExecute() throws SQLException {
        //підключення успішне, але помилка при самому записі
        when(DatabaseManager.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenThrow(new SQLException("Помилка під час виконання INSERT"));
        boolean result = buildRepository.saveBuild("Збірка з помилкою запиту", mockConfig);
        assertFalse(result, "Метод має повернути false при падінні під час виконання запиту");
    }
}