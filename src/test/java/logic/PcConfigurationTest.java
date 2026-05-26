package logic;
import components.*;
import enums.RamType;
import enums.SocketType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PcConfigurationTest {

    private PcConfiguration config;

    @BeforeEach
    void setUp() {
        config = new PcConfiguration();
    }

    private void setupPerfectBuild() {
        Motherboard mobo = mock(Motherboard.class);
        when(mobo.getSocketType()).thenReturn(SocketType.AM5);
        when(mobo.getSupportedRamType()).thenReturn(RamType.DDR5);
        when(mobo.getRamSlots()).thenReturn(4);
        when(mobo.getM2Slots()).thenReturn(2);
        when(mobo.getSataPorts()).thenReturn(4);
        when(mobo.getPrice()).thenReturn(200.0);
        when(mobo.getPowerConsumption()).thenReturn(40);
        when(mobo.getName()).thenReturn("ASUS B650");

        Processor cpu = mock(Processor.class);
        when(cpu.getSocketType()).thenReturn(SocketType.AM5);
        when(cpu.getPowerConsumption()).thenReturn(105);
        when(cpu.getPrice()).thenReturn(300.0);
        when(cpu.getName()).thenReturn("Ryzen 5 7600X");

        RAM ram1 = mock(RAM.class);
        when(ram1.getRamType()).thenReturn(RamType.DDR5);
        when(ram1.getPrice()).thenReturn(50.0);
        when(ram1.getPowerConsumption()).thenReturn(5);

        RAM ram2 = mock(RAM.class);
        when(ram2.getRamType()).thenReturn(RamType.DDR5);
        when(ram2.getPrice()).thenReturn(50.0);
        when(ram2.getPowerConsumption()).thenReturn(5);

        GraphicsCard gpu = mock(GraphicsCard.class);
        when(gpu.getLengthMm()).thenReturn(300);
        when(gpu.getPowerConsumption()).thenReturn(200);
        when(gpu.getPrice()).thenReturn(500.0);

        CpuCooler cooler = mock(CpuCooler.class);
        when(cooler.getTdpCapacity()).thenReturn(220);
        when(cooler.isWaterCooled()).thenReturn(false);
        when(cooler.getHeightMm()).thenReturn(150);
        when(cooler.getPowerConsumption()).thenReturn(5);
        when(cooler.getPrice()).thenReturn(60.0);

        PcCase pcCase = mock(PcCase.class);
        when(pcCase.getMaxGpuLengthMm()).thenReturn(350);
        when(pcCase.getMaxCpuCoolerHeightMm()).thenReturn(160);
        when(pcCase.getPowerConsumption()).thenReturn(5);
        when(pcCase.getPrice()).thenReturn(90.0);

        PowerSupply psu = mock(PowerSupply.class);
        when(psu.getWattage()).thenReturn(600);
        when(psu.getPowerConsumption()).thenReturn(10);
        when(psu.getPrice()).thenReturn(100.0);

        Storage m2Storage = mock(Storage.class);
        when(m2Storage.getStorageType()).thenReturn("NVME_M2");
        when(m2Storage.getPowerConsumption()).thenReturn(5);
        when(m2Storage.getPrice()).thenReturn(60.0);

        Storage sataStorage = mock(Storage.class);
        when(sataStorage.getStorageType()).thenReturn("HDD_SATA");
        when(sataStorage.getPowerConsumption()).thenReturn(5);
        when(sataStorage.getPrice()).thenReturn(40.0);

        config.setMotherboard(mobo);
        config.setProcessor(cpu);
        config.setGraphicsCard(gpu);
        config.setCpuCooler(cooler);
        config.setPcCase(pcCase);
        config.setPowerSupply(psu);
        config.addRam(ram1);
        config.addRam(ram2);
        config.addStorage(m2Storage);
        config.addStorage(sataStorage);
    }



    @Test
    void testCalculateTotals() {
        setupPerfectBuild();
        assertEquals(1450.0, config.calculateTotalPrice(), 0.001);
        assertEquals(385, config.calculateTotalPowerConsumption());
    }

    @Test
    void testGetBuildSummaryAndPrint() {
        String emptySummary = config.getBuildSummary();
        assertTrue(emptySummary.contains("--- Не встановлено ---"));
        setupPerfectBuild();
        String fullSummary = config.getBuildSummary();
        assertTrue(fullSummary.contains("Ryzen 5 7600X"));
        assertTrue(fullSummary.contains("ASUS B650"));
        assertDoesNotThrow(() -> PcConfiguration.printSummary(config));
    }

    @Test
    void testCheckCompatibility_PerfectBuild() {
        setupPerfectBuild();
        List<String> errors = config.checkCompatibility();
        assertTrue(errors.isEmpty(), "Ідеальна збірка не повинна мати помилок сумісності");
    }

    @Test
    void testCheckCompatibility_NoMotherboard() {
        setupPerfectBuild();
        config.setMotherboard(null);

        List<String> errors = config.checkCompatibility();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Не обрано материнську плату"));
    }

    @Test
    void testCheckCompatibility_SocketMismatch() {
        setupPerfectBuild();
        Processor badCpu = mock(Processor.class);
        when(badCpu.getSocketType()).thenReturn(SocketType.LGA1700);
        config.setProcessor(badCpu);

        List<String> errors = config.checkCompatibility();
        assertTrue(errors.stream().anyMatch(e -> e.contains("Несумісність сокетів")));
    }

    @Test
    void testCheckCompatibility_RamSlotAndTypeMismatch() {
        setupPerfectBuild();
        Motherboard strictMobo = config.getMotherboard();
        when(strictMobo.getRamSlots()).thenReturn(1);

        RAM badRam = mock(RAM.class);
        when(badRam.getRamType()).thenReturn(RamType.DDR4);
        config.addRam(badRam);

        List<String> errors = config.checkCompatibility();
        assertTrue(errors.stream().anyMatch(e -> e.contains("Забагато оперативної пам'яті")));
        assertTrue(errors.stream().anyMatch(e -> e.contains("Несумісність пам'яті")));
    }

    @Test
    void testCheckCompatibility_StorageLimits() {
        setupPerfectBuild();
        Storage extraM2_1 = mock(Storage.class); when(extraM2_1.getStorageType()).thenReturn("NVME_M2");
        Storage extraM2_2 = mock(Storage.class); when(extraM2_2.getStorageType()).thenReturn("M.2 PCIe");
        config.addStorage(extraM2_1);
        config.addStorage(extraM2_2);

        Motherboard mobo = config.getMotherboard();
        when(mobo.getSataPorts()).thenReturn(0);

        List<String> errors = config.checkCompatibility();
        assertTrue(errors.stream().anyMatch(e -> e.contains("Забагато M.2 накопичувачів")));
        assertTrue(errors.stream().anyMatch(e -> e.contains("Забагато SATA накопичувачів")));
    }

    @Test
    void testCheckCompatibility_PsuTooWeak() {
        setupPerfectBuild();
        PowerSupply weakPsu = mock(PowerSupply.class);
        when(weakPsu.getWattage()).thenReturn(300);
        config.setPowerSupply(weakPsu);

        List<String> errors = config.checkCompatibility();
        assertTrue(errors.stream().anyMatch(e -> e.contains("Недостатня потужність блоку живлення")));
    }

    @Test
    void testCheckCompatibility_CoolerTooWeak() {
        setupPerfectBuild();
        CpuCooler weakCooler = mock(CpuCooler.class);
        when(weakCooler.getTdpCapacity()).thenReturn(65);
        config.setCpuCooler(weakCooler);

        List<String> errors = config.checkCompatibility();
        assertTrue(errors.stream().anyMatch(e -> e.contains("Слабке охолодження")));
    }

    @Test
    void testCheckCompatibility_PhysicalDimensionsExceeded() {
        setupPerfectBuild();

        GraphicsCard bigGpu = mock(GraphicsCard.class);
        when(bigGpu.getLengthMm()).thenReturn(400);
        config.setGraphicsCard(bigGpu);

        CpuCooler tallCooler = mock(CpuCooler.class);
        when(tallCooler.isWaterCooled()).thenReturn(false);
        when(tallCooler.getHeightMm()).thenReturn(170);
        config.setCpuCooler(tallCooler);

        List<String> errors = config.checkCompatibility();
        assertTrue(errors.stream().anyMatch(e -> e.contains("Відеокарта не влізе")));
        assertTrue(errors.stream().anyMatch(e -> e.contains("Кулер не влізе")));
    }

    @Test
    void testSimulateDatabaseCrash() {
        assertDoesNotThrow(() -> config.simulateDatabaseCrash());
    }
    @Test
    void testSettersAndGetters() {
        PcConfiguration config = new PcConfiguration();
        Processor cpu = mock(Processor.class);
        Motherboard mobo = mock(Motherboard.class);
        PowerSupply psu = mock(PowerSupply.class);
        GraphicsCard gpu = mock(GraphicsCard.class);
        CpuCooler cooler = mock(CpuCooler.class);
        PcCase pcCase = mock(PcCase.class);
        RAM ram = mock(RAM.class);
        Storage storage = mock(Storage.class);

        config.setProcessor(cpu);
        config.setMotherboard(mobo);
        config.setPowerSupply(psu);
        config.setGraphicsCard(gpu);
        config.setCpuCooler(cooler);
        config.setPcCase(pcCase);

        config.addRam(ram);
        config.addStorage(storage);
        assertEquals(cpu, config.getProcessor(), "Гетер процесора має повертати правильний об'єкт");
        assertEquals(mobo, config.getMotherboard(), "Гетер плати має повертати правильний об'єкт");
        assertEquals(psu, config.getPowerSupply(), "Гетер БЖ має повертати правильний об'єкт");
        assertEquals(gpu, config.getGraphicsCard(), "Гетер відеокарти має повертати правильний об'єкт");
        assertEquals(cooler, config.getCpuCooler(), "Гетер кулера має повертати правильний об'єкт");
        assertEquals(pcCase, config.getPcCase(), "Гетер корпусу має повертати правильний об'єкт");
        assertEquals(1, config.getRamSticks().size());
        assertTrue(config.getRamSticks().contains(ram), "Список RAM має містити додану плашку");
        assertEquals(1, config.getStorageDevices().size());
        assertTrue(config.getStorageDevices().contains(storage), "Список накопичувачів має містити доданий диск");
    }
}