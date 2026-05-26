package gui;

import components.*;
import database.DatabaseManager;
import database.DataSeeder;
import logic.PcConfiguration;
import service.BuildService;
import service.CatalogService;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javafx.stage.FileChooser;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainApp extends Application {
    private static final Logger logger = LogManager.getLogger(MainApp.class);

    private Stage window;
    private CatalogService catalogService;
    private BuildService buildService;

    // Дані
    private ObservableList<ComputerComponent> masterCatalogData = FXCollections.observableArrayList();
    private ObservableList<ComputerComponent> filteredCatalogData = FXCollections.observableArrayList();
    private ObservableList<ComputerComponent> buildData = FXCollections.observableArrayList();

    // Елементи UI конструктора
    private Label totalPriceLabel;
    private Label totalPowerLabel;
    private TextArea compatibilityLog;
    private int currentEditingBuildId = -1; // -1 означає, що це нова збірка, а не редагування

    @Override
    public void init() throws Exception {
        DatabaseManager.initializeDatabase();
        new DataSeeder().seedDataFromJson();
        catalogService = new CatalogService();
        buildService = new BuildService();
    }

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        window.setTitle("PC Builder");

        masterCatalogData.addAll(catalogService.getAllComponentsSortedByPrice(true));
        filteredCatalogData.addAll(masterCatalogData);

        // Запускаємо відразу в Головне Меню
        openMainMenu();
        window.show();
    }
    // ==========================================
    // ДОПОМІЖНІ МЕТОДИ ДЛЯ ФІЛЬТРІВ
    // ==========================================
    private double parseDouble(String text, double defaultValue) {
        try {
            return text == null || text.trim().isEmpty() ? defaultValue : Double.parseDouble(text.replace(",", "."));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int parseInt(String text, int defaultValue) {
        try {
            return text == null || text.trim().isEmpty() ? defaultValue : Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Універсально дістаємо обсяг пам'яті для будь-якого компонента
    private int getComponentMemory(ComputerComponent c) {
        if (c instanceof components.RAM r) return r.getCapacityGB();
        if (c instanceof components.Storage s) return s.getCapacityGB();
        if (c instanceof components.GraphicsCard g) return g.getVramGB();
        return 0; // Для ЦП, БЖ, Материнок - 0
    }

    // Дістаємо частоту (тільки для ЦП)
    private double getComponentClockSpeed(ComputerComponent c) {
        if (c instanceof components.Processor p) return p.getCoreClock();
        return 0.0;
    }

    // ==========================================
    // НАВІГАЦІЯ (РОУТИНГ)
    // ==========================================

    private void openMainMenu() {
        VBox menuPane = new VBox(25);
        menuPane.setAlignment(Pos.CENTER);
        menuPane.setStyle("-fx-background-color: #f0f2f5;");

        Label title = new Label("🖥 PC Builder");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Button newBuildBtn = new Button("➕ Створити нову збірку");
        newBuildBtn.setStyle("-fx-font-size: 18px; -fx-padding: 15 40; -fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        newBuildBtn.setOnAction(e -> openBuilder(null));

        Button savedBuildsBtn = new Button("📂 Мої збережені збірки");
        savedBuildsBtn.setStyle("-fx-font-size: 18px; -fx-padding: 15 40;");
        savedBuildsBtn.setOnAction(e -> openSavedBuildsMenu());

        // --- КНОПКА ТЕСТУВАННЯ КРИТИЧНОЇ ПОМИЛКИ (EMAIL) ---
        Button crashTestBtn = new Button("🔥 Тест критичної помилки (Email)");
        crashTestBtn.setStyle("-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-color: #ff9800; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-radius: 5;");
        crashTestBtn.setOnAction(e -> {
            // Викликаємо твій метод симуляції з PcConfiguration
            new PcConfiguration().simulateDatabaseCrash();
            showAlert("Симуляція успішна", "Критичну помилку згенеровано та записано в лог.\nЯкщо Log4j2 налаштовано правильно, лист вже летить на твою пошту!");
        });

        // --- КНОПКА ВИХОДУ ---
        Button exitBtn = new Button("🚪 Вийти з програми");
        exitBtn.setStyle("-fx-font-size: 16px; -fx-padding: 10 30; -fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold;");
        exitBtn.setOnAction(e -> {
            logger.info("Завершення роботи програми...");
            javafx.application.Platform.exit();
            System.exit(0);
        });

        // Групуємо адміністративні кнопки (тест і вихід) поруч
        HBox adminButtons = new HBox(15);
        adminButtons.setAlignment(Pos.CENTER);
        adminButtons.getChildren().addAll(crashTestBtn, exitBtn);

        menuPane.getChildren().addAll(title, newBuildBtn, savedBuildsBtn, adminButtons);
        window.setScene(new Scene(menuPane, 1200, 750));
    }

    private void openBuilder(SavedBuild existingBuild) {
        buildData.clear();
        if (existingBuild == null) {
            currentEditingBuildId = -1;
            logger.info("Відкрито конструктор: Створення НОВОЇ збірки.");
            if (compatibilityLog != null) compatibilityLog.setText("Додайте деталі та натисніть 'Перевірити'.");
        } else {
            currentEditingBuildId = existingBuild.getId();
            logger.info("Відкрито конструктор: РЕДАГУВАННЯ збірки (ID: {}, Назва: '{}')", existingBuild.getId(), existingBuild.getName());
            // Підтягуємо деталі з каталогу за їх назвами, які дістали з БД
            for (String compName : existingBuild.getComponentNames()) {
                masterCatalogData.stream()
                        .filter(c -> c.getName().equals(compName))
                        .findFirst()
                        .ifPresent(buildData::add);
            }
        }

        BorderPane builderRoot = new BorderPane();
        builderRoot.setPadding(new Insets(10));

        // Верхня панель (Назад + Зберегти)
        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(0, 0, 10, 0));

        Button backBtn = new Button("⬅ Назад до меню");
        backBtn.setOnAction(e -> openMainMenu());

        Button saveBtn = new Button("💾 Зберегти збірку");
        saveBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        saveBtn.setOnAction(e -> saveCurrentBuildFlow());

        topBar.getChildren().addAll(backBtn, saveBtn);

        builderRoot.setTop(topBar);
        builderRoot.setLeft(createLeftCatalogPane());
        builderRoot.setCenter(createCenterBuildPane());
        builderRoot.setRight(createRightAnalyticsPane());

        updateAnalytics();
        window.setScene(new Scene(builderRoot, 1200, 750));
    }

    private void openSavedBuildsMenu() {
        VBox pane = new VBox(15);
        pane.setAlignment(Pos.CENTER);
        pane.setPadding(new Insets(30));

        Label title = new Label("📂 Ваші збережені збірки");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        ListView<SavedBuild> list = new ListView<>();
        list.getItems().addAll(buildService.getAllSavedBuilds());
        list.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(SavedBuild item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("ID: %d | Назва: %s | Вартість: $%.2f | %d Вт | К-ть деталей: %d",
                            item.getId(), item.getName(), item.getTotalPrice(), item.getTotalPower(), item.getComponentNames().size()));
                    setStyle("-fx-font-size: 16px; -fx-padding: 10;");
                }
            }
        });

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER);

        Button editBtn = new Button("✏ Редагувати");
        editBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");
        editBtn.setOnAction(e -> {
            SavedBuild selected = list.getSelectionModel().getSelectedItem();
            if (selected != null) openBuilder(selected);
        });

        Button delBtn = new Button("🗑 Видалити");
        delBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 14px;");
        delBtn.setOnAction(e -> {
            SavedBuild selected = list.getSelectionModel().getSelectedItem();
            if (selected != null) {
                buildService.deleteBuild(selected.getId());
                list.getItems().remove(selected);
            }
        });

        Button backBtn = new Button("⬅ Назад до меню");
        backBtn.setStyle("-fx-font-size: 14px;");
        backBtn.setOnAction(e -> openMainMenu());

        btnBox.getChildren().addAll(backBtn, editBtn, delBtn);
        pane.getChildren().addAll(title, list, btnBox);

        window.setScene(new Scene(pane, 1200, 750));
    }

    // ==========================================
    // ЛОГІКА ЗБЕРЕЖЕННЯ
    // ==========================================

    private void saveCurrentBuildFlow() {
        if (buildData.isEmpty()) {
            logger.warn("Спроба зберегти порожню збірку. Дія відхилена.");
            showAlert("Помилка", "Збірка порожня. Додайте хоча б один компонент!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(currentEditingBuildId == -1 ? "Моя нова збірка" : "Оновлена збірка");
        dialog.setTitle("Збереження збірки");
        dialog.setHeaderText("Введіть ім'я для цієї конфігурації:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String name = result.get().trim();
            double price = buildData.stream().mapToDouble(ComputerComponent::getPrice).sum();
            int power = buildData.stream().mapToInt(ComputerComponent::getPowerConsumption).sum();

            // Витягуємо лише назви для БД
            List<String> compNames = buildData.stream().map(ComputerComponent::getName).collect(Collectors.toList());

            if (currentEditingBuildId == -1) {
                buildService.saveBuild(name, price, power, compNames);
            } else {
                buildService.updateBuild(currentEditingBuildId, name, price, power, compNames);
            }
            showAlert("Успіх!", "Збірку «" + name + "» збережено успішно.");
            logger.info("Збірку було успішно збережено");
            openMainMenu();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // ==========================================
    // ВІЗУАЛЬНІ ПАНЕЛІ КОНСТРУКТОРА (як були раніше)
    // ==========================================

    // ==========================================
    // 1. ЛІВА ПАНЕЛЬ: РОЗШИРЕНИЙ КАТАЛОГ (З ФІЛЬТРАМИ)
    // ==========================================
    private VBox createLeftCatalogPane() {
        VBox pane = new VBox(10);
        pane.setPrefWidth(400);
        pane.setPadding(new Insets(10));
        pane.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #ddd; -fx-border-radius: 5;");

        Label title = new Label("🛒 Каталог деталей");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField searchField = new TextField();
        searchField.setPromptText("Пошук за назвою чи виробником...");

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("Всі категорії", "PROCESSOR", "GRAPHICS_CARD", "MOTHERBOARD", "RAM", "STORAGE", "POWER_SUPPLY", "CASE", "CPU_COOLER");
        categoryBox.setValue("Всі категорії");
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        // --- БЛОК 1: ДІАПАЗОНИ ПАРАМЕТРІВ (GridPane для красивого вирівнювання) ---
        GridPane rangeGrid = new GridPane();
        rangeGrid.setHgap(5); rangeGrid.setVgap(5);

        TextField minPrice = new TextField(); minPrice.setPromptText("Від"); minPrice.setPrefWidth(60);
        TextField maxPrice = new TextField(); maxPrice.setPromptText("До"); maxPrice.setPrefWidth(60);
        rangeGrid.addRow(0, new Label("Ціна ($):"), minPrice, maxPrice);

        TextField minMem = new TextField(); minMem.setPromptText("Від"); minMem.setPrefWidth(60);
        TextField maxMem = new TextField(); maxMem.setPromptText("До"); maxMem.setPrefWidth(60);
        rangeGrid.addRow(1, new Label("Пам'ять (ГБ):"), minMem, maxMem);

        TextField minFreq = new TextField(); minFreq.setPromptText("Від"); minFreq.setPrefWidth(60);
        TextField maxFreq = new TextField(); maxFreq.setPromptText("До"); maxFreq.setPrefWidth(60);
        rangeGrid.addRow(2, new Label("Частота ЦП:"), minFreq, maxFreq);

        TextField minTdp = new TextField(); minTdp.setPromptText("Від"); minTdp.setPrefWidth(60);
        TextField maxTdp = new TextField(); maxTdp.setPromptText("До"); maxTdp.setPrefWidth(60);
        rangeGrid.addRow(3, new Label("TDP Кулера (Вт):"), minTdp, maxTdp); // Зміни номер рядка, якщо 3 вже зайнятий

        TextField minGpuLen = new TextField(); minGpuLen.setPromptText("Від"); minGpuLen.setPrefWidth(60);
        TextField maxGpuLen = new TextField(); maxGpuLen.setPromptText("До"); maxGpuLen.setPrefWidth(60);
        rangeGrid.addRow(4, new Label("Під GPU (мм):"), minGpuLen, maxGpuLen);

        TitledPane filtersPane = new TitledPane("Діапазони", rangeGrid);
        filtersPane.setExpanded(false); // За замовчуванням згорнуто, щоб не займати місце

        // --- БЛОК 2: РОЗШИРЕНЕ СОРТУВАННЯ ---
        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll(
                "Від дешевих до дорогих", "Від дорогих до дешевих",
                "За енергоспоживанням (зростання)",
                "За назвою (А-Я)", "За назвою (Я-А)",
                "За обсягом пам'яті (спадання)"
        );
        sortBox.setValue("Від дешевих до дорогих");
        sortBox.setMaxWidth(Double.MAX_VALUE);

        // --- ЛОГІКА ФІЛЬТРАЦІЇ ТА СОРТУВАННЯ ---
        Runnable applyFilters = () -> {
            Stream<ComputerComponent> stream = masterCatalogData.stream();

            // 1. Категорія
            if (!categoryBox.getValue().equals("Всі категорії")) {
                String selectedCategory = categoryBox.getValue();
                stream = stream.filter(c -> {
                    if (selectedCategory.equals("PROCESSOR") && c instanceof Processor) return true;
                    if (selectedCategory.equals("GRAPHICS_CARD") && c instanceof GraphicsCard) return true;
                    if (selectedCategory.equals("MOTHERBOARD") && c instanceof Motherboard) return true;
                    if (selectedCategory.equals("RAM") && c instanceof RAM) return true;
                    if (selectedCategory.equals("STORAGE") && c instanceof Storage) return true;
                    if (selectedCategory.equals("POWER_SUPPLY") && c instanceof PowerSupply) return true;
                    if (selectedCategory.equals("CASE") && c instanceof PcCase) return true;
                    if (selectedCategory.equals("CPU_COOLER") && c instanceof CpuCooler) return true;
                    return false;
                });
            }

            // 2. Пошук
            if (!searchField.getText().isEmpty()) {
                String req = searchField.getText().toLowerCase();
                stream = stream.filter(c -> c.getName().toLowerCase().contains(req) || c.getManufacturer().toLowerCase().contains(req));
            }

            // 3. Діапазони
            // Ціна
            double pMin = parseDouble(minPrice.getText(), 0);
            double pMax = parseDouble(maxPrice.getText(), Double.MAX_VALUE);
            stream = stream.filter(c -> c.getPrice() >= pMin && c.getPrice() <= pMax);

            // Пам'ять (відсіює процесори, материнки тощо, якщо фільтр активний)
            if (!minMem.getText().isEmpty() || !maxMem.getText().isEmpty()) {
                int mMin = parseInt(minMem.getText(), 0);
                int mMax = parseInt(maxMem.getText(), Integer.MAX_VALUE);
                stream = stream.filter(c -> {
                    int mem = getComponentMemory(c);
                    return mem > 0 && mem >= mMin && mem <= mMax;
                });
            }

            // Частота (залишає тільки процесори, якщо фільтр активний)
            if (!minFreq.getText().isEmpty() || !maxFreq.getText().isEmpty()) {
                double fMin = parseDouble(minFreq.getText(), 0);
                double fMax = parseDouble(maxFreq.getText(), Double.MAX_VALUE);
                stream = stream.filter(c -> getComponentClockSpeed(c) > 0 && getComponentClockSpeed(c) >= fMin && getComponentClockSpeed(c) <= fMax);
            }
            // Фільтр для Кулерів (за розсіюваною потужністю TDP)
            if (!minTdp.getText().isEmpty() || !maxTdp.getText().isEmpty()) {
                int tMin = parseInt(minTdp.getText(), 0);
                int tMax = parseInt(maxTdp.getText(), Integer.MAX_VALUE);
                stream = stream.filter(c -> {
                    if (c instanceof components.CpuCooler cooler) {
                        return cooler.getTdpCapacity() >= tMin && cooler.getTdpCapacity() <= tMax;
                    }
                    return false; // Якщо шукаємо кулер за TDP, інші деталі приховуємо
                });
            }

            // Фільтр для Корпусів (за максимальною довжиною відеокарти)
            if (!minGpuLen.getText().isEmpty() || !maxGpuLen.getText().isEmpty()) {
                int gMin = parseInt(minGpuLen.getText(), 0);
                int gMax = parseInt(maxGpuLen.getText(), Integer.MAX_VALUE);
                stream = stream.filter(c -> {
                    if (c instanceof components.PcCase pcCase) {
                        return pcCase.getMaxGpuLengthMm() >= gMin && pcCase.getMaxGpuLengthMm() <= gMax;
                    }
                    return false; // Приховуємо все інше, залишаємо тільки корпуси
                });
            }

            // 4. Сортування
            stream = switch (sortBox.getValue()) {
                case "Від дешевих до дорогих" -> stream.sorted(Comparator.comparingDouble(ComputerComponent::getPrice));
                case "Від дорогих до дешевих" -> stream.sorted(Comparator.comparingDouble(ComputerComponent::getPrice).reversed());
                case "За енергоспоживанням (зростання)" -> stream.sorted(Comparator.comparingInt(ComputerComponent::getPowerConsumption));
                case "За назвою (А-Я)" -> stream.sorted(Comparator.comparing(ComputerComponent::getName));
                case "За назвою (Я-А)" -> stream.sorted(Comparator.comparing(ComputerComponent::getName).reversed());
                case "За обсягом пам'яті (спадання)" -> stream.sorted(Comparator.comparingInt(this::getComponentMemory).reversed());
                default -> stream;
            };

            filteredCatalogData.setAll(stream.collect(Collectors.toList()));
        };

        // Прикріплюємо слухачів на всі поля
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        categoryBox.setOnAction(e -> applyFilters.run());
        sortBox.setOnAction(e -> applyFilters.run());
        minPrice.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        maxPrice.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        minMem.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        maxMem.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        minFreq.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        maxFreq.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        minTdp.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        maxTdp.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        minGpuLen.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        maxGpuLen.textProperty().addListener((obs, old, newVal) -> applyFilters.run());
        ListView<ComputerComponent> listView = new ListView<>(filteredCatalogData);
        listView.setCellFactory(param -> new ComponentCell());
        VBox.setVgrow(listView, Priority.ALWAYS);

        Button addButton = new Button("Додати в збірку ➔");
        addButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> {
            ComputerComponent selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                buildData.add(selected);
                updateAnalytics();
            }
        });

        pane.getChildren().addAll(title, searchField, categoryBox, filtersPane, sortBox, listView, addButton);
        return pane;
    }

    private VBox createCenterBuildPane() {
        VBox pane = new VBox(10);
        pane.setPrefWidth(450);
        pane.setPadding(new Insets(10));

        Label title = new Label("🛠 Моя конфігурація");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ListView<ComputerComponent> buildList = new ListView<>(buildData);
        buildList.setCellFactory(param -> new ComponentCell());
        VBox.setVgrow(buildList, Priority.ALWAYS);

        Button removeButton = new Button("❌ Видалити деталь");
        removeButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");
        removeButton.setMaxWidth(Double.MAX_VALUE);
        removeButton.setOnAction(e -> {
            ComputerComponent selected = buildList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                buildData.remove(selected);
                updateAnalytics();
            }
        });

        pane.getChildren().addAll(title, buildList, removeButton);
        return pane;
    }

    private VBox createRightAnalyticsPane() {
        VBox pane = new VBox(15);
        pane.setPrefWidth(300);
        pane.setPadding(new Insets(10));
        pane.setStyle("-fx-background-color: #e8f5e9; -fx-border-color: #c8e6c9; -fx-border-radius: 5;");

        Label title = new Label("📊 Аналітика збірки");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        totalPriceLabel = new Label("Загальна вартість: $0.00");
        totalPriceLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");

        totalPowerLabel = new Label("Енергоспоживання: 0 W");
        totalPowerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Button checkBtn = new Button("✅ Перевірити сумісність");
        checkBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        checkBtn.setMaxWidth(Double.MAX_VALUE);

        // --- ДОДАЄМО НОВУ КНОПКУ ЕКСПОРТУ ---
        Button exportBtn = new Button("📄 Зберегти звіт у файл (.txt)");
        exportBtn.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white; -fx-font-weight: bold;");
        exportBtn.setMaxWidth(Double.MAX_VALUE);
        exportBtn.setOnAction(e -> exportReportToFile());

        compatibilityLog = new TextArea();
        compatibilityLog.setEditable(false);
        compatibilityLog.setWrapText(true);
        VBox.setVgrow(compatibilityLog, Priority.ALWAYS);

        checkBtn.setOnAction(e -> runCompatibilityCheck());

        // --- ДОДАЄМО КНОПКУ В ПАНЕЛЬ ---
        pane.getChildren().addAll(title, totalPriceLabel, totalPowerLabel, new Separator(), checkBtn, exportBtn, compatibilityLog);
        return pane;
    }

    private void updateAnalytics() {
        double price = buildData.stream().mapToDouble(ComputerComponent::getPrice).sum();
        int power = buildData.stream().mapToInt(ComputerComponent::getPowerConsumption).sum();
        totalPriceLabel.setText(String.format("Загальна вартість: $%.2f", price));
        totalPowerLabel.setText(String.format("Енергоспоживання: %d W", power));
    }

    private void runCompatibilityCheck() {
        if (buildData.isEmpty()) {
            compatibilityLog.setText("Збірка порожня.");
            return;
        }
        logger.info("Користувач запустив перевірку сумісності. Кількість деталей: {}", buildData.size()); // <--- ДОДАТИ ЦЕ

        PcConfiguration config = new PcConfiguration();
        for (ComputerComponent component : buildData) {
            if (component instanceof Processor p) config.setProcessor(p);
            else if (component instanceof Motherboard m) config.setMotherboard(m);
            else if (component instanceof GraphicsCard g) config.setGraphicsCard(g);
            else if (component instanceof RAM r) config.addRam(r);
            else if (component instanceof PowerSupply ps) config.setPowerSupply(ps);
            else if (component instanceof Storage s) config.addStorage(s);
            else if (component instanceof CpuCooler c) config.setCpuCooler(c);
            else if (component instanceof PcCase cse) config.setPcCase(cse);
        }

        List<String> errors = config.checkCompatibility();
        if (errors.isEmpty()) {
            logger.info("Перевірка сумісності: УСПІХ. Конфліктів не знайдено.");
            compatibilityLog.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
            compatibilityLog.setText("\n✅ Успіх! Усі компоненти ідеально сумісні.");
        } else {
            logger.warn("Перевірка сумісності: ЗНАЙДЕНО ПОМИЛКИ ({} шт.)", errors.size());
            compatibilityLog.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
            StringBuilder sb = new StringBuilder("\n❌ Знайдено проблеми:\n\n");
            for (String error : errors) sb.append(" ⚠ ").append(error).append("\n");
            compatibilityLog.setText(sb.toString());
        }
    }

    // Клас для красивого відображення списків із ПІДКАЗКАМИ ПРИ НАВЕДЕННІ
    // Клас для красивого відображення списків із ПІДКАЗКАМИ ПРИ НАВЕДЕННІ
    private static class ComponentCell extends ListCell<ComputerComponent> {
        private final Tooltip tooltip = new Tooltip();

        public ComponentCell() {
            tooltip.setStyle("-fx-font-size: 14px; -fx-background-color: rgba(0,0,0,0.8); -fx-text-fill: white; -fx-padding: 10px;");
            tooltip.setShowDelay(javafx.util.Duration.millis(200));
        }

        @Override
        protected void updateItem(ComputerComponent item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                setTooltip(null);
            } else {
                String type = item.getClass().getSimpleName();
                String keyFeature = ""; // Основна інформація в рядку

                StringBuilder tooltipText = new StringBuilder();
                tooltipText.append(item.getName()).append("\n");
                tooltipText.append("Виробник: ").append(item.getManufacturer()).append("\n");
                tooltipText.append(String.format("Ціна: $%.2f\n", item.getPrice()));
                tooltipText.append("Споживання: ").append(item.getPowerConsumption()).append(" Вт\n");
                tooltipText.append("--------------------\n");

                if (item instanceof components.Processor p) {
                    keyFeature = String.format(" [%s, %d Ядер, %.1f GHz]", p.getSocketType(), p.getCoreCount(), p.getCoreClock());
                    tooltipText.append("Сокет: ").append(p.getSocketType()).append("\n");
                    tooltipText.append("Ядра: ").append(p.getCoreCount()).append("\n");
                    tooltipText.append(String.format("Частота: %.1f GHz (Boost: %.1f GHz)", p.getCoreClock(), p.getBoostClock()));

                } else if (item instanceof components.Motherboard m) {
                    keyFeature = String.format(" [%s, %s]", m.getSocketType(), m.getSupportedRamType());
                    tooltipText.append("Сокет: ").append(m.getSocketType()).append("\n");
                    tooltipText.append("Пам'ять: ").append(m.getSupportedRamType()).append("\n");
                    tooltipText.append("Слоти RAM: ").append(m.getRamSlots()).append("\n");
                    tooltipText.append("Слоти M.2: ").append(m.getM2Slots()).append("\n");
                    tooltipText.append("SATA порти: ").append(m.getSataPorts());

                } else if (item instanceof components.GraphicsCard g) {
                    keyFeature = String.format(" [%d GB VRAM]", g.getVramGB());
                    tooltipText.append("Відеопам'ять: ").append(g.getVramGB()).append(" ГБ\n");
                    tooltipText.append("Довжина: ").append(g.getLengthMm()).append(" мм");

                } else if (item instanceof components.RAM r) {
                    keyFeature = String.format(" [%d GB %s %d MHz]", r.getCapacityGB(), r.getRamType(), r.getFrequency());
                    tooltipText.append("Об'єм: ").append(r.getCapacityGB()).append(" ГБ\n");
                    tooltipText.append("Тип пам'яті: ").append(r.getRamType()).append("\n");
                    tooltipText.append("Частота: ").append(r.getFrequency()).append(" МГц");

                } else if (item instanceof components.Storage s) {
                    keyFeature = String.format(" [%d GB, %s]", s.getCapacityGB(), s.getStorageType());
                    tooltipText.append("Об'єм: ").append(s.getCapacityGB()).append(" ГБ\n");
                    tooltipText.append("Інтерфейс/Тип: ").append(s.getStorageType());

                } else if (item instanceof components.PowerSupply ps) {
                    keyFeature = String.format(" [%d W, %s]", ps.getWattage(), ps.getEfficiencyRating());
                    tooltipText.append("Потужність: ").append(ps.getWattage()).append(" Вт\n");
                    tooltipText.append("Сертифікація: ").append(ps.getEfficiencyRating() != null ? ps.getEfficiencyRating() : "Немає").append("\n");
                    tooltipText.append("Модульність: ").append(ps.isModular() ? "Модульний" : "Не модульний");
                }
                else if (item instanceof components.CpuCooler clr) {
                keyFeature = String.format(" [%s, TDP: %dW]", clr.isWaterCooled() ? "Водянка" : "Повітря", clr.getTdpCapacity());
                tooltipText.append("Тип: ").append(clr.isWaterCooled() ? "Водяне охолодження\n" : "Повітряне охолодження\n");
                tooltipText.append("Макс. розсіювання (TDP): ").append(clr.getTdpCapacity()).append(" Вт\n");
                if (!clr.isWaterCooled()) tooltipText.append("Висота: ").append(clr.getHeightMm()).append(" мм");

            } else if (item instanceof components.PcCase cse) {
                keyFeature = String.format(" [Форм: %s]", cse.getFormFactor());
                tooltipText.append("Форм-фактор: ").append(cse.getFormFactor()).append("\n");
                tooltipText.append("Макс. довжина відеокарти: ").append(cse.getMaxGpuLengthMm()).append(" мм\n");
                tooltipText.append("Макс. висота кулера: ").append(cse.getMaxCpuCoolerHeightMm()).append(" мм");
            }

                setText(String.format("[%s] %s%s\nВартість: $%.2f | %d W",
                        type, item.getName(), keyFeature, item.getPrice(), item.getPowerConsumption()));

                tooltip.setText(tooltipText.toString());
                setTooltip(tooltip);
            }
        }
    }
    // ==========================================
// ЛОГІКА ЕКСПОРТУ В ТЕКСТОВИЙ ФАЙЛ
// ==========================================
    private void exportReportToFile() {
        if (buildData.isEmpty()) {
            showAlert("Помилка", "Збірка порожня. Немає що експортувати!");
            return;
        }

        // Відкриваємо діалог збереження файлу
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Зберегти звіт про збірку ПК");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстові файли (*.txt)", "*.txt"));
        String defaultFileName = "Збірка_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm")) + ".txt";
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(window);

        if (file != null) {
            // Збираємо конфігурацію для перевірки
            PcConfiguration config = new PcConfiguration();
            for (ComputerComponent component : buildData) {
                if (component instanceof Processor p) config.setProcessor(p);
                else if (component instanceof Motherboard m) config.setMotherboard(m);
                else if (component instanceof GraphicsCard g) config.setGraphicsCard(g);
                else if (component instanceof RAM r) config.addRam(r);
                else if (component instanceof PowerSupply ps) config.setPowerSupply(ps);
                else if (component instanceof Storage s) config.addStorage(s);
                else if (component instanceof CpuCooler c) config.setCpuCooler(c);
                else if (component instanceof PcCase cse) config.setPcCase(cse);
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("==================================================\n");
                writer.write("        ЗВІТ ПРО КОНФІГУРАЦІЮ СИСТЕМИ ПК          \n");
                writer.write("==================================================\n");
                writer.write("Дата генерації: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + "\n");
                writer.write("==================================================\n\n");

                writer.write("1. ОБРАНІ КОМПЛЕКТУЮЧІ:\n");
                writer.write(String.format(" - %-18s : %s\n", "Процесор", config.getProcessor() != null ? config.getProcessor().getName() : "Не обрано"));
                writer.write(String.format(" - %-18s : %s\n", "Материнська плата", config.getMotherboard() != null ? config.getMotherboard().getName() : "Не обрано"));
                writer.write(String.format(" - %-18s : %s\n", "Відеокарта", config.getGraphicsCard() != null ? config.getGraphicsCard().getName() : "Не обрано"));
                writer.write(String.format(" - %-18s : %s\n", "Охолодження", config.getCpuCooler() != null ? config.getCpuCooler().getName() : "Не обрано"));
                writer.write(String.format(" - %-18s : %s\n", "Блок живлення", config.getPowerSupply() != null ? config.getPowerSupply().getName() : "Не обрано"));
                writer.write(String.format(" - %-18s : %s\n", "Корпус", config.getPcCase() != null ? config.getPcCase().getName() : "Не обрано"));

                writer.write(" - Оперативна пам'ять:\n");
                if (config.getRamSticks().isEmpty()) {
                    writer.write("     [Не обрано]\n");
                } else {
                    config.getRamSticks().forEach(ram -> {
                        try {
                            writer.write("     * " + ram.getName() + "\n");
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }

                writer.write(" - Накопичувачі:\n");
                if (config.getStorageDevices().isEmpty()) {
                    writer.write("     [Не обрано]\n");
                } else {
                    config.getStorageDevices().forEach(storage -> {
                        try {
                            writer.write("     * " + storage.getName() + "\n");
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }

                writer.write("\n==================================================\n");
                writer.write("2. ТЕХНІКО-ЕКОНОМІЧНІ ПОКАЗНИКИ:\n");
                writer.write("==================================================\n");
                writer.write(String.format(" Загальна вартість : %.2f $\n", config.calculateTotalPrice()));
                writer.write(String.format(" Енергоспоживання  : %d Вт\n", config.calculateTotalPowerConsumption()));
                writer.write("==================================================\n\n");

                writer.write("3. СТАТУС СУМІСНОСТІ:\n");
                writer.write("==================================================\n");
                List<String> errors = config.checkCompatibility();
                if (errors.isEmpty()) {
                    writer.write(" [УСПІХ] Конфліктів не виявлено. Система стабільна.\n");
                } else {
                    writer.write(" [УВАГА] Знайдено проблеми сумісності:\n");
                    for (String error : errors) {
                        writer.write("   [!] " + error + "\n");
                    }
                }
                writer.write("==================================================\n");

                logger.info("Текстовий звіт успішно збережено у файл: {}", file.getAbsolutePath());
                showAlert("Успіх", "Звіт успішно збережено у файл!");

            } catch (IOException e) {
                logger.error("Помилка під час збереження звіту у файл", e);
                showAlert("Помилка", "Не вдалося зберегти файл. Деталі в логах.");
            }
        }
    }

    public static void main(String[] args) { launch(args); }
}