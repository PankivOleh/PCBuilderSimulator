package components;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    @Test
    void testConstructorAndGetters_ValidData() {
        String name = "Samsung 980 PRO";
        String manufacturer = "Samsung";
        double price = 119.99;
        int powerConsumption = 8;
        String storageType = "M.2 NVMe";
        int capacityGB = 1000;
        Storage storage = new Storage(
                name, manufacturer, price, powerConsumption,
                storageType, capacityGB
        );

        assertEquals(storageType, storage.getStorageType(), "Тип накопичувача має збігатися");
        assertEquals(capacityGB, storage.getCapacityGB(), "Об'єм накопичувача має збігатися");
        assertEquals(name, storage.getName());
        assertEquals(manufacturer, storage.getManufacturer());
        assertEquals(price, storage.getPrice(), 0.001);
        assertEquals(powerConsumption, storage.getPowerConsumption());
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        Storage storage = new Storage(null, "", 0.0, 0, null, 0);
        assertNull(storage.getStorageType(), "Тип накопичувача має коректно приймати null");
        assertEquals(0, storage.getCapacityGB(), "Об'єм може дорівнювати 0 у граничному випадку");
        assertNull(storage.getName());
        assertEquals("", storage.getManufacturer());
    }
}