package components;

import enums.RamType;
import enums.SocketType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MotherboardTest {

    @Test
    void testConstructorAndGetters_ValidData() {
        String name = "ROG STRIX B650-A GAMING WIFI";
        String manufacturer = "ASUS";
        double price = 249.99;
        int powerConsumption = 40;
        SocketType socket = SocketType.AM5;
        RamType ram = RamType.DDR5;
        int ramSlots = 4;
        int sataPorts = 4;
        int m2Slots = 3;

        Motherboard motherboard = new Motherboard(
                name, manufacturer, price, powerConsumption,
                socket, ram, ramSlots, sataPorts, m2Slots
        );
        assertEquals(socket, motherboard.getSocketType(), "Тип сокета має збігатися");
        assertEquals(ram, motherboard.getSupportedRamType(), "Тип підтримуваної пам'яті має збігатися");
        assertEquals(ramSlots, motherboard.getRamSlots(), "Кількість слотів оперативної пам'яті має збігатися");
        assertEquals(sataPorts, motherboard.getSataPorts(), "Кількість портів SATA має збігатися");
        assertEquals(m2Slots, motherboard.getM2Slots(), "Кількість слотів M.2 має збігатися");
        assertEquals(name, motherboard.getName());
        assertEquals(manufacturer, motherboard.getManufacturer());
        assertEquals(price, motherboard.getPrice(), 0.001);
        assertEquals(powerConsumption, motherboard.getPowerConsumption());
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        Motherboard motherboard = new Motherboard(null, "", 0.0, 0, null, null, 0, 0, 0);
        assertNull(motherboard.getSocketType(), "Сокет має коректно приймати null");
        assertNull(motherboard.getSupportedRamType(), "Тип пам'яті має коректно приймати null");
        assertEquals(0, motherboard.getRamSlots(), "Слоти RAM можуть дорівнювати 0");
        assertEquals(0, motherboard.getSataPorts(), "Порти SATA можуть дорівнювати 0");
        assertEquals(0, motherboard.getM2Slots(), "Слоти M.2 можуть дорівнювати 0");
    }
}