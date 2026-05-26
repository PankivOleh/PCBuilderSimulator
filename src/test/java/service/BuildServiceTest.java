package service;
import components.SavedBuild;
import database.DatabaseManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class BuildServiceTest {

    private BuildService buildService;
    private MockedStatic<DatabaseManager> mockedDatabaseManager;
    private Connection mockConnection;
    private Statement mockStatement;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() throws Exception {
        buildService = new BuildService();
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);

        mockedDatabaseManager = mockStatic(DatabaseManager.class);
        mockedDatabaseManager.when(DatabaseManager::getConnection).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    }

    @AfterEach
    void tearDown() {
        mockedDatabaseManager.close();
    }

    @Test
    void testGetAllSavedBuilds() throws Exception {
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);

        when(mockResultSet.getInt("id")).thenReturn(1);
        when(mockResultSet.getString("name")).thenReturn("My Build");
        when(mockResultSet.getDouble("total_price")).thenReturn(1000.0);
        when(mockResultSet.getInt("total_power")).thenReturn(500);
        when(mockResultSet.getString("component_names")).thenReturn("[\"CPU\", \"GPU\"]");
        List<SavedBuild> builds = buildService.getAllSavedBuilds();
        assertEquals(1, builds.size());
        SavedBuild build = builds.get(0);
        assertEquals(1, build.getId());
        assertEquals("My Build", build.getName());
        assertEquals(1000.0, build.getTotalPrice(), 0.001);
        assertEquals(500, build.getTotalPower());
        assertEquals(Arrays.asList("CPU", "GPU"), build.getComponentNames());
    }

    @Test
    void testSaveBuild() throws Exception {
        List<String> compNames = Arrays.asList("RAM1", "RAM2");
        buildService.saveBuild("New Build", 150.0, 10, compNames);
        verify(mockPreparedStatement).setString(1, "New Build");
        verify(mockPreparedStatement).setDouble(2, 150.0);
        verify(mockPreparedStatement).setInt(3, 10);
        verify(mockPreparedStatement).setString(4, "[\"RAM1\",\"RAM2\"]");
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    void testUpdateBuild() throws Exception {
        List<String> compNames = Arrays.asList("GPU");
        buildService.updateBuild(2, "Updated Build", 600.0, 250, compNames);
        verify(mockPreparedStatement).setString(1, "Updated Build");
        verify(mockPreparedStatement).setDouble(2, 600.0);
        verify(mockPreparedStatement).setInt(3, 250);
        verify(mockPreparedStatement).setString(4, "[\"GPU\"]");
        verify(mockPreparedStatement).setInt(5, 2);
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    void testDeleteBuild() throws Exception {
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);
        buildService.deleteBuild(3);
        verify(mockPreparedStatement).setInt(1, 3);
        verify(mockPreparedStatement, times(2)).executeUpdate();
    }
}