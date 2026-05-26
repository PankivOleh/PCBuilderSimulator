package logic;

import components.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class PcConfiguration {
    private Processor processor;
    private Motherboard motherboard;
    private PowerSupply powerSupply;
    private GraphicsCard graphicsCard;
    private CpuCooler cpuCooler;
    private PcCase pcCase;


    private static final Logger logger = LogManager.getLogger(PcConfiguration.class);
    // Використовуємо списки для компонентів, яких може бути декілька
    private List<RAM> ramSticks = new ArrayList<>();
    private List<Storage> storageDevices = new ArrayList<>();

    public void setProcessor(Processor processor) { this.processor = processor; }
    public void setMotherboard(Motherboard motherboard) { this.motherboard = motherboard; }
    public void setPowerSupply(PowerSupply powerSupply) { this.powerSupply = powerSupply; }
    public void setGraphicsCard(GraphicsCard graphicsCard) { this.graphicsCard = graphicsCard; }
    public void setCpuCooler(CpuCooler cpuCooler) { this.cpuCooler = cpuCooler; }
    public void setPcCase(PcCase pcCase) { this.pcCase = pcCase; }

    public Processor getProcessor() {
        return processor;
    }

    public Motherboard getMotherboard() {
        return motherboard;
    }

    public PowerSupply getPowerSupply() {
        return powerSupply;
    }

    public GraphicsCard getGraphicsCard() {
        return graphicsCard;
    }

    public CpuCooler getCpuCooler() {
        return cpuCooler;
    }

    public PcCase getPcCase() {
        return pcCase;
    }

    public List<RAM> getRamSticks() {
        return ramSticks;
    }

    public List<Storage> getStorageDevices() {
        return storageDevices;
    }

    public void addRam(RAM ram) { this.ramSticks.add(ram); }
    public void addStorage(Storage storage) { this.storageDevices.add(storage); }

    public String getBuildSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=================================================================\n");
        sb.append("                        ПОТОЧНА ЗБІРКА ПК                        \n");
        sb.append("=================================================================\n");

        if (processor != null) {
            sb.append(String.format("[ЦП]    %-20s | %-8s | %3d Вт | $%.2f\n",
                    processor.getName(), processor.getSocketType(), processor.getPowerConsumption(), processor.getPrice()));
        } else {
            sb.append("[ЦП]    --- Не встановлено ---\n");
        }

        if (motherboard != null) {
            sb.append(String.format("[Плата] %-20s | %-8s | %3d Вт | $%.2f\n",
                    motherboard.getName(), motherboard.getSocketType(), motherboard.getPowerConsumption(), motherboard.getPrice()));
        } else {
            sb.append("[Плата] --- Не встановлено ---\n");
        }

        if (graphicsCard != null) {
            sb.append(String.format("[GPU]   %-20s | %2dGB VRAM| %3d Вт | $%.2f\n",
                    graphicsCard.getName(), graphicsCard.getVramGB(), graphicsCard.getPowerConsumption(), graphicsCard.getPrice()));
        } else {
            sb.append("[GPU]   --- Не встановлено ---\n");
        }

        if (!ramSticks.isEmpty()) {
            for (int i = 0; i < ramSticks.size(); i++) {
                RAM r = ramSticks.get(i);
                sb.append(String.format("[ОЗП %d] %-20s | %2dGB %-4s | %3d Вт | $%.2f\n",
                        i + 1, r.getName(), r.getCapacityGB(), r.getRamType(), r.getPowerConsumption(), r.getPrice()));
            }
        } else {
            sb.append("[ОЗП]   --- Не встановлено ---\n");
        }

        if (!storageDevices.isEmpty()) {
            for (int i = 0; i < storageDevices.size(); i++) {
                Storage s = storageDevices.get(i);
                String interfaceInfo = s.getStorageType() != null ? s.getStorageType() : "Unknown";
                if(interfaceInfo.length() > 10) interfaceInfo = interfaceInfo.substring(0, 10) + "..";

                sb.append(String.format("[ПЗП %d] %-20s | %4dGB %-6s | %3d Вт | $%.2f\n",
                        i + 1, s.getName(), s.getCapacityGB(), interfaceInfo, s.getPowerConsumption(), s.getPrice()));
            }
        } else {
            sb.append("[ПЗП]   --- Не встановлено ---\n");
        }
        if (cpuCooler != null) {
            String type = cpuCooler.isWaterCooled() ? "Водяне" : "Повітряне";
            sb.append(String.format("[Кулер] %-20s | %-8s | %3d Вт | $%.2f\n",
                    cpuCooler.getName(), type, cpuCooler.getPowerConsumption(), cpuCooler.getPrice()));
        } else {
            sb.append("[Кулер] --- Не встановлено ---\n");
        }

        if (powerSupply != null) {
            String eff = powerSupply.getEfficiencyRating() != null ? powerSupply.getEfficiencyRating() : "Stand.";
            sb.append(String.format("[БЖ]    %-20s | %4dW %-6s | %3d Вт | $%.2f\n",
                    powerSupply.getName(), powerSupply.getWattage(), eff, powerSupply.getPowerConsumption(), powerSupply.getPrice()));
        } else {
            sb.append("[БЖ]    --- Не встановлено ---\n");
        }
        if (pcCase != null) {
            sb.append(String.format("[Корпус] %-19s | %-8s | %3d Вт | $%.2f\n",
                    pcCase.getName(), "Case", pcCase.getPowerConsumption(), pcCase.getPrice()));
        } else {
            sb.append("[Корпус] --- Не встановлено ---\n");
        }

        sb.append("-----------------------------------------------------------------\n");
        sb.append(String.format("ЗАГАЛЬНА ВАРТІСТЬ:                            $%.2f\n", calculateTotalPrice()));
        sb.append(String.format("ЗАГАЛЬНЕ СПОЖИВАННЯ СИСТЕМИ:                  %d Вт\n", calculateTotalPowerConsumption()));
        sb.append("=================================================================\n");

        return sb.toString();
    }

    public static void printSummary(PcConfiguration pc) {
        System.out.println(pc.getBuildSummary());

        System.out.println(">>> РЕЗУЛЬТАТИ ПЕРЕВІРКИ ЗБІРКИ <<<");
        List<String> errors = pc.checkCompatibility();

        if (errors.isEmpty()) {
            System.out.println("✅ СТАТУС: Збірка ідеальна! Усі компоненти сумісні.");
        } else {
            System.out.println("❌ СТАТУС: Знайдено помилки сумісності!");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        System.out.println("---------------------------------\n");
    }

    public double calculateTotalPrice() {
        double total = 0;
        if (processor != null) total += processor.getPrice();
        if (motherboard != null) total += motherboard.getPrice();
        if (powerSupply != null) total += powerSupply.getPrice();
        if (graphicsCard != null) total += graphicsCard.getPrice();
        if (cpuCooler != null) total += cpuCooler.getPrice();
        if (pcCase != null) total += pcCase.getPrice();

        for (RAM ram : ramSticks) total += ram.getPrice();
        for (Storage storage : storageDevices) total += storage.getPrice();

        return total;
    }

    public int calculateTotalPowerConsumption() {
        int total = 0;
        if (processor != null) total += processor.getPowerConsumption();
        if (motherboard != null) total += motherboard.getPowerConsumption();
        // Блок живлення не додаємо до суми споживання інших деталей,
        // адже його потужність (Wattage) — це те, що він видає, а споживання — втрати (можна залишити 15 Вт для самого БЖ)
        if (powerSupply != null) total += powerSupply.getPowerConsumption();
        if (graphicsCard != null) total += graphicsCard.getPowerConsumption();
        if (cpuCooler != null) total += cpuCooler.getPowerConsumption();
        if (pcCase != null) total += pcCase.getPowerConsumption();

        for (RAM ram : ramSticks) total += ram.getPowerConsumption();
        for (Storage storage : storageDevices) total += storage.getPowerConsumption();

        return total;
    }

    public List<String> checkCompatibility() {
        logger.info("Початок перевірки сумісності збірки ПК...");
        List<String> errors = new ArrayList<>();

        if (motherboard == null) {
            String msg = "Не обрано материнську плату. Перевірка сумісності неможлива.";
            errors.add(msg);
            logger.warn(msg);
            return errors;
        }

        // 1. Перевірка процесора
        if (processor != null && processor.getSocketType() != motherboard.getSocketType()) {
            errors.add("Несумісність сокетів: Процесор (" + processor.getSocketType() +
                    ") та Плата (" + motherboard.getSocketType() + ").");
        }

        // 2. Перевірка оперативної пам'яті (кількість і тип)
        if (ramSticks.size() > motherboard.getRamSlots()) {
            errors.add("Забагато оперативної пам'яті: обрано " + ramSticks.size() +
                    " плашок, але на платі лише " + motherboard.getRamSlots() + " слотів.");
        }
        for (RAM ram : ramSticks) {
            if (ram.getRamType() != motherboard.getSupportedRamType()) {
                errors.add("Несумісність пам'яті: плашка " + ram.getName() + " (" + ram.getRamType() +
                        ") не підходить до плати (" + motherboard.getSupportedRamType() + ").");
            }
        }

        // 3. Перевірка накопичувачів (розділяємо M.2 та SATA на основі String)
        int m2Count = 0;
        int sataCount = 0;

        for (Storage storage : storageDevices) {
            String type = storage.getStorageType() != null ? storage.getStorageType().toUpperCase() : "";
            if (type.contains("M.2") || type.contains("NVME") || type.contains("PCIE")) {
                m2Count++;
            } else if (type.contains("SATA")) {
                sataCount++;
            } else {
                // Якщо тип невідомий (наприклад, старі IDE/PATA), зарахуємо до SATA,
                sataCount++;
            }
        }

        if (m2Count > motherboard.getM2Slots()) {
            errors.add("Забагато M.2 накопичувачів: обрано " + m2Count +
                    ", але плата підтримує лише " + motherboard.getM2Slots() + ".");
        }
        if (sataCount > motherboard.getSataPorts()) {
            errors.add("Забагато SATA накопичувачів: обрано " + sataCount +
                    ", але плата має лише " + motherboard.getSataPorts() + " портів.");
        }

        // 4. Перевірка потужності Блоку живлення
        if (powerSupply != null) {
            int requiredPower = calculateTotalPowerConsumption();
            // Віднімаємо споживання самого блоку живлення (оскільки він сам себе живить
            if (powerSupply.getWattage() < requiredPower * 1.2) {
                errors.add("Недостатня потужність блоку живлення. Потрібно мінімум: " + (int)(requiredPower * 1.2) + " Вт.");
            }
        }
        // 5. Перевірка Кулера та Процесора (TDP)
        if (processor != null && cpuCooler != null) {
            // Бажано, щоб кулер міг розсіяти на 10-20% більше тепла, ніж споживає процесор
            if (cpuCooler.getTdpCapacity() < processor.getPowerConsumption()) {
                errors.add("Слабке охолодження: Кулер (" + cpuCooler.getTdpCapacity() + "W) не впорається з процесором (" + processor.getPowerConsumption() + "W).");
            }
        }

        // 6. Перевірка Корпусу (Фізичні розміри)
        if (pcCase != null) {
            // Перевірка довжини відеокарти
            if (graphicsCard != null && graphicsCard.getLengthMm() > pcCase.getMaxGpuLengthMm()) {
                errors.add("Відеокарта не влізе: Довжина GPU (" + graphicsCard.getLengthMm() + " мм) більша за ліміт корпусу (" + pcCase.getMaxGpuLengthMm() + " мм).");
            }

            // Перевірка висоти кулера (якщо він повітряний)
            if (cpuCooler != null && !cpuCooler.isWaterCooled() && cpuCooler.getHeightMm() > pcCase.getMaxCpuCoolerHeightMm()) {
                errors.add("Кулер не влізе: Висота кулера (" + cpuCooler.getHeightMm() + " мм) більша за ліміт корпусу (" + pcCase.getMaxCpuCoolerHeightMm() + " мм).");
            }
        }

        if (!errors.isEmpty()) {
            logger.warn("Перевірка завершена. Знайдено помилок: {}", errors.size());
        } else {
            logger.info("Перевірка успішна. Збірка ідеальна!");
        }
        return errors;
    }

    public void simulateDatabaseCrash() {
        try {
            throw new RuntimeException("Відмова підключення до бази даних!");
        } catch (Exception e) {
            logger.error("Сталася критична помилка в системі!", e);
        }
    }
}