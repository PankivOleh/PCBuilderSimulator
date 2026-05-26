package components;

import components.ComputerComponent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ComputerComponentTest {

    // Створюємо конкретний клас-спадкоємець для тестування абстрактного класу
    private static class DummyComponent extends ComputerComponent {
        public DummyComponent(String name, String manufacturer, double price, int powerConsumption) {
            super(name, manufacturer, price, powerConsumption);
        }
    }

    @Test
    void testConstructorAndGetters_ValidData() {
        String expectedName = "Ryzen 5 7600";
        String expectedManufacturer = "AMD";
        double expectedPrice = 229.99;
        int expectedPower = 65;
        ComputerComponent component = new DummyComponent(
                expectedName,
                expectedManufacturer,
                expectedPrice,
                expectedPower
        );
        assertEquals(expectedName, component.getName(), "Назва компонента має збігатися");
        assertEquals(expectedManufacturer, component.getManufacturer(), "Виробник має збігатися");
        assertEquals(expectedPrice, component.getPrice(), 0.001, "Ціна має збігатися");
        assertEquals(expectedPower, component.getPowerConsumption(), "Енергоспоживання має збігатися");
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        ComputerComponent component = new DummyComponent(null, "", -50.0, 0);
        assertNull(component.getName(), "Назва має коректно приймати null");
        assertEquals("", component.getManufacturer(), "Виробник має коректно приймати пустий рядок");
        assertEquals(-50.0, component.getPrice(), 0.001, "Ціна має коректно зберігати від'ємні значення (якщо немає валідації)");
        assertEquals(0, component.getPowerConsumption(), "Енергоспоживання має коректно приймати значення 0");
    }
}