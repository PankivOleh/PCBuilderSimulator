package gui;

import components.*;
import database.DatabaseManager;
import enums.RamType;
import enums.SocketType;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.FileChooser;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import javafx.stage.Stage;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class)
class MainAppTest {

    private static MockedStatic<DatabaseManager> mockedDbManager;
    private MainApp app;
    private MainApp mainAppInstance;

    @BeforeAll
    static void setupGlobalMocks() throws Exception {
        mockedDbManager = mockStatic(DatabaseManager.class);
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        mockedDbManager.when(DatabaseManager::getConnection).thenReturn(mockConn);
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);
    }

    @AfterAll
    static void tearDownGlobalMocks() {
        if (mockedDbManager != null) {
            mockedDbManager.close();
        }
    }
    @BeforeEach
    void setUp() {
        mainAppInstance = new MainApp();
    }

    @Start
    public void start(Stage stage) throws Exception {
        app = new MainApp();
        app.init();
        app.start(stage);
    }


    @SuppressWarnings("unchecked")
    private void addComponentSafely(ComputerComponent component) throws Exception {
        Field field = MainApp.class.getDeclaredField("buildData");
        field.setAccessible(true);
        ObservableList<ComputerComponent> buildData = (ObservableList<ComputerComponent>) field.get(app);
        Platform.runLater(() -> buildData.add(component));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void selectFirstItemInBuildList(FxRobot robot) throws Exception {
        Field field = MainApp.class.getDeclaredField("buildData");
        field.setAccessible(true);
        ObservableList<ComputerComponent> buildData = (ObservableList<ComputerComponent>) field.get(app);

        Platform.runLater(() -> {
            // Знаходимо ListView, який прив'язаний до збірки
            robot.lookup(".list-view").queryAllAs(ListView.class).forEach(lv -> {
                if (lv.getItems() == buildData) {
                    lv.getSelectionModel().select(0);
                }
            });
        });
    }


    @Test
    void testParseDouble() throws Exception {
        // Дістаємо приватний метод з MainApp
        Method parseDoubleMethod = MainApp.class.getDeclaredMethod("parseDouble", String.class, double.class);
        parseDoubleMethod.setAccessible(true);

        // 1. Коректний рядок із крапкою
        assertEquals(150.50, (double) parseDoubleMethod.invoke(mainAppInstance, "150.50", 0.0), 0.001);

        // 2. Коректний рядок із комою (має замінитися на крапку: "150,75" -> 150.75)
        assertEquals(150.75, (double) parseDoubleMethod.invoke(mainAppInstance, "150,75", 0.0), 0.001);

        // 3. Null (має повернути дефолтне значення)
        assertEquals(10.0, (double) parseDoubleMethod.invoke(mainAppInstance, null, 10.0), 0.001);

        // 4. Порожній рядок або лише пробіли (має повернути дефолтне значення)
        assertEquals(5.0, (double) parseDoubleMethod.invoke(mainAppInstance, "   ", 5.0), 0.001);

        // 5. Некоректний формат тексту (викличе NumberFormatException і поверне дефолтне значення)
        assertEquals(7.5, (double) parseDoubleMethod.invoke(mainAppInstance, "abc", 7.5), 0.001);
    }


    @Test
    void testParseInt() throws Exception {
        Method parseIntMethod = MainApp.class.getDeclaredMethod("parseInt", String.class, int.class);
        parseIntMethod.setAccessible(true);

        // 1. Коректне ціле число
        assertEquals(42, (int) parseIntMethod.invoke(mainAppInstance, "42", 0));

        // 2. Null значення
        assertEquals(5, (int) parseIntMethod.invoke(mainAppInstance, null, 5));

        // 3. Порожній рядок
        assertEquals(5, (int) parseIntMethod.invoke(mainAppInstance, "", 5));

        // 4. Некоректний текстовий формат
        assertEquals(10, (int) parseIntMethod.invoke(mainAppInstance, "abc", 10));

        // 5. Дробове число (parseInt приймає лише цілі, тому викине виняток і поверне дефолт)
        assertEquals(3, (int) parseIntMethod.invoke(mainAppInstance, "42.5", 3));
    }

    @Test
    void testGetComponentMemory() throws Exception {
        Method getMemoryMethod = MainApp.class.getDeclaredMethod("getComponentMemory", ComputerComponent.class);
        getMemoryMethod.setAccessible(true);


        // 1. Тест для RAM (має повернути capacityGB)
        RAM ram = new RAM("RAM", "Corsair", 100, 5, RamType.DDR5, 32, 6000);
        assertEquals(32, (int) getMemoryMethod.invoke(mainAppInstance, ram));

        // 2. Тест для Storage (має повернути capacityGB)
        Storage storage = new Storage("SSD", "Samsung", 120, 4, "NVMe", 1000);
        assertEquals(1000, (int) getMemoryMethod.invoke(mainAppInstance, storage));

        // 3. Тест для GraphicsCard (має повернути vramGB)
        GraphicsCard gpu = new GraphicsCard("RTX 4070", "ASUS", 600, 200, 12, 300);
        assertEquals(12, (int) getMemoryMethod.invoke(mainAppInstance, gpu));

        // 4. Тест для іншого компонента (наприклад, Процесор), для якого метод має повертати 0
        Processor cpu = new Processor("Ryzen", "AMD", 300, 105, SocketType.AM5, 6, 4.7, 5.3);
        assertEquals(0, (int) getMemoryMethod.invoke(mainAppInstance, cpu));
    }


    @Test
    void testGetComponentClockSpeed() throws Exception {
        Method getClockSpeedMethod = MainApp.class.getDeclaredMethod("getComponentClockSpeed", ComputerComponent.class);
        getClockSpeedMethod.setAccessible(true);

        // 1. Тестуємо Processor (повинен повернути базовану частоту coreClock)
        Processor cpu = new Processor("Ryzen 5", "AMD", 200, 65, SocketType.AM5, 6, 3.8, 5.1);
        assertEquals(3.8, (double) getClockSpeedMethod.invoke(mainAppInstance, cpu), 0.001);

        // 2. Тестуємо компонент, який не є процесором (наприклад, Блок живлення), має повернути 0.0
        PowerSupply psu = new PowerSupply("PSU", "Corsair", 90, 10, 750, "Gold", true);
        assertEquals(0.0, (double) getClockSpeedMethod.invoke(mainAppInstance, psu), 0.001);
    }

    @Test
    void testMainMenuButtonsAndNavigation(FxRobot robot) {
        verifyThatNodeExists(robot, "➕ Створити нову збірку");
        robot.clickOn("➕ Створити нову збірку");
        verifyThatNodeExists(robot, "⬅ Назад до меню");
        robot.clickOn("⬅ Назад до меню");
        robot.clickOn("📂 Мої збережені збірки");
        verifyThatNodeExists(robot, "📂 Ваші збережені збірки");
    }

    @Test
    void testCatalogFilters(FxRobot robot) {
        robot.clickOn("➕ Створити нову збірку");
        robot.sleep(200);

        TextField searchField = robot.lookup(".text-field").nth(0).queryAs(TextField.class);
        robot.clickOn(searchField).write("Ryzen");

        robot.clickOn("Діапазони");

        TextField minPrice = robot.lookup(".text-field").nth(1).queryAs(TextField.class);
        TextField maxPrice = robot.lookup(".text-field").nth(2).queryAs(TextField.class);
        robot.clickOn(minPrice).write("100");
        robot.clickOn(maxPrice).write("500");

        ComboBox<String> categoryBox = robot.lookup(".combo-box").nth(0).queryComboBox();
        Platform.runLater(() -> categoryBox.setValue("PROCESSOR"));
        robot.sleep(200);

        assertNotNull(searchField.getText());
    }

    @Test
    void testAddRemoveAndCheckCompatibility(FxRobot robot) throws Exception {
        robot.clickOn("➕ Створити нову збірку");
        robot.sleep(200);

        // 1. Безпечно додаємо деталь напряму в пам'ять
        Processor testCpu = new Processor("Intel i7", "Intel", 300, 65, SocketType.LGA1700, 8, 3.5, 4.8);
        addComponentSafely(testCpu);
        robot.sleep(500);

        // 2. Перевіряємо сумісність
        robot.clickOn("✅ Перевірити сумісність");
        robot.sleep(500); // Чекаємо на рендер тексту

        TextArea log = robot.lookup(".text-area").queryAs(TextArea.class);
        assertTrue(log.getText().contains("Не обрано материнську плату"), "Лог має містити помилку про відсутність плати. Поточний текст: " + log.getText());

        // 3. Видаляємо деталь
        selectFirstItemInBuildList(robot);
        robot.sleep(200);
        robot.clickOn("❌ Видалити деталь");
        robot.sleep(200);

        // Перевіряємо, що список очистився
        Field field = MainApp.class.getDeclaredField("buildData");
        field.setAccessible(true);
        ObservableList<?> buildData = (ObservableList<?>) field.get(app);
        assertTrue(buildData.isEmpty(), "Список має бути порожнім після видалення");
    }


    @Test
    void testExportReportToFile(FxRobot robot) throws Exception {
        robot.clickOn("➕ Створити нову збірку");
        robot.sleep(200);

        RAM ram = new RAM("Corsair Vengeance", "Corsair", 80, 5, RamType.DDR5, 32, 6000);
        addComponentSafely(ram);
        robot.sleep(500);

        robot.clickOn("📄 Зберегти звіт у файл (.txt)");
        robot.sleep(1000); // Чекаємо, поки вікно Windows повністю завантажиться

        // Натискаємо Enter (віртуальний робот тисне кнопку "Зберегти" у системному вікні)
        robot.type(KeyCode.ENTER);
        robot.sleep(1500); // Чекаємо, поки програма згенерує файл і покаже Alert "Успіх"

        // Натискаємо Enter, щоб закрити вікно "Успіх"
        robot.type(KeyCode.ENTER);
        robot.sleep(200);

    }

    @Test
    void testSaveBuildFlow(FxRobot robot) throws Exception {
        robot.clickOn("➕ Створити нову збірку");
        robot.sleep(200);

        // Спроба зберегти порожню збірку (теж викликаємо без Platform.runLater)
        robot.clickOn("💾 Зберегти збірку");
        robot.sleep(500);
        robot.type(KeyCode.ENTER); // Закриваємо помилку "Збірка порожня"
        robot.sleep(200);

        // Додаємо деталь для успішного збереження
        addComponentSafely(new Storage("Samsung 980", "Samsung", 100, 5, "M.2 NVMe", 1000));
        robot.sleep(500);

        // Натискаємо зберегти для валідної збірки
        robot.clickOn("💾 Зберегти збірку");
        robot.sleep(500);

        // Вводимо назву у TextInputDialog і підтверджуємо
        robot.write("My Super PC").type(KeyCode.ENTER);
        robot.sleep(500);

        // Закриваємо фінальний Alert про успішне збереження в БД
        robot.type(KeyCode.ENTER);
        robot.sleep(200);
    }


    @Test
    void testComponentCellRendering() throws Exception {
        Class<?> cellClass = Class.forName("gui.MainApp$ComponentCell");
        ListCell<ComputerComponent> cell = (ListCell<ComputerComponent>) cellClass.getDeclaredConstructor().newInstance();

        Method updateItemMethod = cellClass.getDeclaredMethod("updateItem", ComputerComponent.class, boolean.class);
        updateItemMethod.setAccessible(true);

        Platform.runLater(() -> {
            try {
                updateItemMethod.invoke(cell, null, true);
                assertNull(cell.getText());

                Processor cpu = new Processor("Ryzen 9", "AMD", 500, 120, SocketType.AM5, 12, 4.0, 5.6);
                updateItemMethod.invoke(cell, cpu, false);
                assertTrue(cell.getText().contains("Ryzen 9"));

                CpuCooler cooler = new CpuCooler("NZXT Kraken", "NZXT", 150, 10, 280, 0, true);
                updateItemMethod.invoke(cell, cooler, false);
                assertTrue(cell.getText().contains("Водянка"));

                PcCase pcCase = new PcCase("H510", "NZXT", 90, 0, "ATX", 381, 165);
                updateItemMethod.invoke(cell, pcCase, false);
                assertTrue(cell.getText().contains("ATX"));

            } catch (Exception e) {
                fail("Помилка під час виклику ComponentCell: " + e.getMessage());
            }
        });
    }

    private void verifyThatNodeExists(FxRobot robot, String text) {
        assertNotNull(robot.lookup(text).query(), "Елемент з текстом '" + text + "' має існувати на екрані");
    }
}