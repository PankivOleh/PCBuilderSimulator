package service;
import components.*;
import database.DatabaseManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CatalogServiceTest {

    private CatalogService catalogService;
    private MockedStatic<DatabaseManager> mockedDatabaseManager;
    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() throws SQLException {
        catalogService = new CatalogService();
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        mockedDatabaseManager = mockStatic(DatabaseManager.class);
        mockedDatabaseManager.when(DatabaseManager::getConnection).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    }

    @AfterEach
    void tearDown() {
        mockedDatabaseManager.close();
    }

    @Test
    void testGetAllComponentsSortedByPrice_Ascending() throws SQLException {
        when(mockResultSet.next()).thenReturn(true, false); // Повертаємо 1 рядок, потім кінець
        when(mockResultSet.getString("category")).thenReturn("PROCESSOR");
        when(mockResultSet.getString("json_data")).thenReturn("{\"name\": \"Ryzen 5\", \"price\": 200.0}");

        List<ComputerComponent> components = catalogService.getAllComponentsSortedByPrice(true);

        assertEquals(1, components.size(), "Має повернутися 1 компонент");
        assertTrue(components.get(0) instanceof Processor, "Компонент має бути процесором");
        assertEquals("Ryzen 5", components.get(0).getName());

        verify(mockConnection).prepareStatement(contains("ASC"));
    }

    @Test
    void testGetAllComponentsSortedByPrice_Descending() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);
        catalogService.getAllComponentsSortedByPrice(false);
        verify(mockConnection).prepareStatement(contains("DESC"));
    }

    @Test
    void testFindComponentsByCategory_AndTestAllSwitchBranches() throws SQLException {
        when(mockResultSet.next()).thenReturn(
                true, true, true, true, true,
                true, true, true, true, true, false
        );

        when(mockResultSet.getString("category")).thenReturn(
                "PROCESSOR", "CPU", "GRAPHICS_CARD", "MOTHERBOARD", "POWER_SUPPLY",
                "RAM", "MEMORY", "STORAGE", "CPU_COOLER", "CASE"
        );

        when(mockResultSet.getString("json_data")).thenReturn("{\"name\": \"TestComponent\"}");

        List<ComputerComponent> components = catalogService.findComponentsByCategory("ANY");

        assertEquals(10, components.size(), "Всі 10 категорій мають бути успішно розпарсені");
        assertTrue(components.get(0) instanceof Processor);
        assertTrue(components.get(1) instanceof Processor);
        assertTrue(components.get(2) instanceof GraphicsCard);
        assertTrue(components.get(3) instanceof Motherboard);
        assertTrue(components.get(4) instanceof PowerSupply);
        assertTrue(components.get(5) instanceof RAM);
        assertTrue(components.get(6) instanceof RAM);
        assertTrue(components.get(7) instanceof Storage);
        assertTrue(components.get(8) instanceof CpuCooler);
        assertTrue(components.get(9) instanceof PcCase);

        // Перевіряємо, що параметр був переданий у PreparedStatement
        verify(mockPreparedStatement).setObject(1, "ANY");
    }

    @Test
    void testMapResultSetToComponent_UnknownCategory() throws SQLException {

        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getString("category")).thenReturn("UNKNOWN_CATEGORY");
        when(mockResultSet.getString("json_data")).thenReturn("{}");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> catalogService.findComponentsByCategory("UNKNOWN"));

        assertTrue(exception.getMessage().contains("Невідома категорія компонента в БД"));
    }

    @Test
    void testExecuteQuery_HandlesSqlException() throws SQLException {
        when(DatabaseManager.getConnection()).thenThrow(new SQLException("Штучна помилка бази даних"));

        List<ComputerComponent> components = catalogService.findComponentsByCategory("RAM");

        assertNotNull(components, "Метод не повинен повертати null");
        assertTrue(components.isEmpty(), "Список має бути порожнім у разі помилки БД");
    }
}