package components;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PowerSupplyTest {

    @Test
    void testConstructorAndGetters_StandardModularPSU() {
        String name = "RM750x";
        String manufacturer = "Corsair";
        double price = 129.99;
        int powerConsumption = 10;
        int wattage = 750;
        String efficiencyRating = "80 Plus Gold";
        boolean isModular = true;
        PowerSupply psu = new PowerSupply(
                name, manufacturer, price, powerConsumption,
                wattage, efficiencyRating, isModular
        );
        assertEquals(wattage, psu.getWattage(), "Номінальна потужність (Ватт) має збігатися");
        assertEquals(efficiencyRating, psu.getEfficiencyRating(), "Сертифікат ефективності має збігатися");
        assertTrue(psu.isModular(), "Цей блок живлення має бути модульним (true)");
        assertEquals(name, psu.getName(), "Назва має збігатися");
        assertEquals(manufacturer, psu.getManufacturer(), "Виробник має збігатися");
        assertEquals(price, psu.getPrice(), 0.001, "Ціна має збігатися");
        assertEquals(powerConsumption, psu.getPowerConsumption(), "Енергоспоживання має збігатися");
    }

    @Test
    void testConstructorAndGetters_NonModularAndEdgeCases() {
        PowerSupply psu = new PowerSupply(null, "", 0.0, 0, 0, null, false);
        assertEquals(0, psu.getWattage(), "Потужність може бути ініціалізована нулем");
        assertNull(psu.getEfficiencyRating(), "Сертифікат ефективності має коректно приймати null (наприклад, БЖ без сертифіката)");
        assertFalse(psu.isModular(), "Блок живлення має бути немодульним (false)");
        assertNull(psu.getName());
        assertEquals("", psu.getManufacturer());
    }
}