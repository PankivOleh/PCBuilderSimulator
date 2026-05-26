package components;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GraphicsCardTest {

    @Test
    void testConstructorAndGetters_StandardGPU() {
        String name = "GeForce RTX 4090";
        String manufacturer = "NVIDIA";
        double price = 1599.99;
        int powerConsumption = 450;
        int vramGB = 24;
        int lengthMm = 342;
        GraphicsCard gpu = new GraphicsCard(name, manufacturer, price, powerConsumption, vramGB, lengthMm);
        assertEquals(vramGB, gpu.getVramGB(), "Об'єм відеопам'яті має збігатися");
        assertEquals(lengthMm, gpu.getLengthMm(), "Довжина відеокарти має збігатися");

        assertEquals(name, gpu.getName(), "Назва має збігатися");
        assertEquals(manufacturer, gpu.getManufacturer(), "Виробник має збігатися");
        assertEquals(price, gpu.getPrice(), 0.001, "Ціна має збігатися");
        assertEquals(powerConsumption, gpu.getPowerConsumption(), "Енергоспоживання має збігатися");
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        GraphicsCard gpu = new GraphicsCard(null, "", 0.0, 0, 0, 0);
        assertEquals(0, gpu.getVramGB(), "VRAM може бути 0 для інтегрованих/специфічних рішень");
        assertEquals(0, gpu.getLengthMm(), "Довжина може приймати значення 0 у граничному випадку");
        assertNull(gpu.getName(), "Назва має коректно приймати null");
        assertEquals("", gpu.getManufacturer());
        assertEquals(0.0, gpu.getPrice(), 0.001);
        assertEquals(0, gpu.getPowerConsumption());
    }
}