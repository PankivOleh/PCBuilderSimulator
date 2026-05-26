package components;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CpuCoolerTest {

    @Test
    void testConstructorAndGetters_AirCooler() {
        String name = "Noctua NH-D15";
        String manufacturer = "Noctua";
        double price = 109.99;
        int powerConsumption = 5;
        int heightMm = 165;
        int tdpCapacity = 220;
        boolean isWaterCooled = false;
        CpuCooler cooler = new CpuCooler(name, manufacturer, price, powerConsumption, heightMm, tdpCapacity, isWaterCooled);
        assertEquals(heightMm, cooler.getHeightMm(), "Висота кулера має збігатися");
        assertEquals(tdpCapacity, cooler.getTdpCapacity(), "TDP має збігатися");
        assertFalse(cooler.isWaterCooled(), "Повітряний кулер не повинен мати статус водяного охолодження");
        assertEquals(name, cooler.getName());
        assertEquals(manufacturer, cooler.getManufacturer());
        assertEquals(price, cooler.getPrice(), 0.001);
        assertEquals(powerConsumption, cooler.getPowerConsumption());
    }

    @Test
    void testConstructorAndGetters_WaterCooler() {
        String name = "NZXT Kraken X73";
        String manufacturer = "NZXT";
        double price = 199.50;
        int powerConsumption = 15;
        int heightMm = 52; // Висота водоблока
        int tdpCapacity = 350;
        boolean isWaterCooled = true;

        CpuCooler cooler = new CpuCooler(name, manufacturer, price, powerConsumption, heightMm, tdpCapacity, isWaterCooled);

        assertEquals(heightMm, cooler.getHeightMm());
        assertEquals(tdpCapacity, cooler.getTdpCapacity());
        assertTrue(cooler.isWaterCooled(), "Система рідинного охолодження повинна мати статус isWaterCooled = true");
    }
}