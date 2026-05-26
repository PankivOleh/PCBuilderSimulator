package components;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PcCaseTest {

    @Test
    void testConstructorAndGetters_ValidData() {
        String name = "NZXT H510";
        String manufacturer = "NZXT";
        double price = 89.99;
        int powerConsumption = 0;
        String formFactor = "ATX Mid Tower";
        int maxGpuLengthMm = 381;
        int maxCpuCoolerHeightMm = 165;
        PcCase pcCase = new PcCase(name, manufacturer, price, powerConsumption,
                formFactor, maxGpuLengthMm, maxCpuCoolerHeightMm);
        assertEquals(formFactor, pcCase.getFormFactor(), "Форм-фактор має збігатися");
        assertEquals(maxGpuLengthMm, pcCase.getMaxGpuLengthMm(), "Максимальна довжина GPU має збігатися");
        assertEquals(maxCpuCoolerHeightMm, pcCase.getMaxCpuCoolerHeightMm(), "Максимальна висота кулера має збігатися");
        assertEquals(name, pcCase.getName());
        assertEquals(manufacturer, pcCase.getManufacturer());
        assertEquals(price, pcCase.getPrice(), 0.001);
        assertEquals(powerConsumption, pcCase.getPowerConsumption());
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        PcCase pcCase = new PcCase(null, "", 0.0, 0, null, 0, 0);
        assertNull(pcCase.getFormFactor(), "Форм-фактор має коректно приймати null");
        assertEquals(0, pcCase.getMaxGpuLengthMm(), "Максимальна довжина GPU може дорівнювати 0");
        assertEquals(0, pcCase.getMaxCpuCoolerHeightMm(), "Максимальна висота кулера може дорівнювати 0");
        assertNull(pcCase.getName());
        assertEquals("", pcCase.getManufacturer());
    }
}