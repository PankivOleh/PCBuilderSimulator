package components;

import enums.SocketType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProcessorTest {

    @Test
    void testConstructorAndGetters_ValidData() {
        String name = "AMD Ryzen 5 7600X";
        String manufacturer = "AMD";
        double price = 249.00;
        int powerConsumption = 105;
        SocketType socket = SocketType.AM5;
        int coreCount = 6;
        double coreClock = 4.7;
        double boostClock = 5.3;
        Processor cpu = new Processor(
                name, manufacturer, price, powerConsumption,
                socket, coreCount, coreClock, boostClock
        );
        assertEquals(socket, cpu.getSocketType(), "Тип сокета має збігатися");
        assertEquals(coreCount, cpu.getCoreCount(), "Кількість ядер має збігатися");
        assertEquals(coreClock, cpu.getCoreClock(), 0.001, "Базова частота має збігатися");
        assertEquals(boostClock, cpu.getBoostClock(), 0.001, "Турбо-частота (Boost) має збігатися");
        assertEquals(name, cpu.getName());
        assertEquals(manufacturer, cpu.getManufacturer());
        assertEquals(price, cpu.getPrice(), 0.001);
        assertEquals(powerConsumption, cpu.getPowerConsumption());
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        Processor cpu = new Processor(null, "", 0.0, 0, null, 0, 0.0, 0.0);
        assertNull(cpu.getSocketType(), "Сокет має коректно приймати null");
        assertEquals(0, cpu.getCoreCount(), "Кількість ядер може дорівнювати 0 у граничному випадку");
        assertEquals(0.0, cpu.getCoreClock(), 0.001, "Базова частота може дорівнювати 0.0");
        assertEquals(0.0, cpu.getBoostClock(), 0.001, "Турбо-частота може дорівнювати 0.0");
    }
}