package components;

import enums.RamType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RAMTest {

    @Test
    void testConstructorAndGetters_ValidData() {
        String name = "Vengeance RGB Pro";
        String manufacturer = "Corsair";
        double price = 89.99;
        int powerConsumption = 5;
        RamType ramType = RamType.DDR4;
        int capacityGB = 16;
        int frequency = 3200;
        RAM ram = new RAM(
                name, manufacturer, price, powerConsumption,
                ramType, capacityGB, frequency
        );
        assertEquals(ramType, ram.getRamType(), "Тип оперативної пам'яті має збігатися");
        assertEquals(capacityGB, ram.getCapacityGB(), "Об'єм пам'яті має збігатися");
        assertEquals(frequency, ram.getFrequency(), "Тактова частота має збігатися");
        assertEquals(name, ram.getName());
        assertEquals(manufacturer, ram.getManufacturer());
        assertEquals(price, ram.getPrice(), 0.001);
        assertEquals(powerConsumption, ram.getPowerConsumption());
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        RAM ram = new RAM(null, "", 0.0, 0, null, 0, 0);
        assertNull(ram.getRamType(), "Тип пам'яті має коректно приймати null");
        assertEquals(0, ram.getCapacityGB(), "Об'єм пам'яті може дорівнювати 0 у граничному випадку");
        assertEquals(0, ram.getFrequency(), "Тактова частота може дорівнювати 0");
    }
}
