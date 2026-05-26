package components;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SavedBuildTest {

    @Test
    void testConstructorAndGetters_ValidData() {
        int id = 1;
        String name = "Мій ігровий ПК";
        double totalPrice = 1450.75;
        int totalPower = 600;
        List<String> componentNames = Arrays.asList("AMD Ryzen 5 7600X", "RTX 4070", "ASUS B650");
        SavedBuild build = new SavedBuild(id, name, totalPrice, totalPower, componentNames);
        assertEquals(id, build.getId(), "ID збірки має збігатися");
        assertEquals(name, build.getName(), "Назва збірки має збігатися");
        assertEquals(totalPrice, build.getTotalPrice(), 0.001, "Загальна вартість має збігатися");
        assertEquals(totalPower, build.getTotalPower(), "Загальне енергоспоживання має збігатися");
        assertIterableEquals(componentNames, build.getComponentNames(), "Список деталей має збігатися");
    }

    @Test
    void testConstructorAndGetters_EdgeCases() {
        SavedBuild build = new SavedBuild(0, null, -10.0, 0, null);
        assertEquals(0, build.getId(), "ID може дорівнювати 0");
        assertNull(build.getName(), "Назва може приймати null");
        assertEquals(-10.0, build.getTotalPrice(), 0.001, "Ціна може бути від'ємною (якщо немає валідації)");
        assertEquals(0, build.getTotalPower(), "Потужність може дорівнювати 0");
        assertNull(build.getComponentNames(), "Список деталей може бути null");
    }

    @Test
    void testConstructorAndGetters_EmptyList() {
        List<String> emptyList = Collections.emptyList();
        SavedBuild build = new SavedBuild(-1, "", 0.0, -50, emptyList);
        assertEquals(-1, build.getId());
        assertEquals("", build.getName());
        assertTrue(build.getComponentNames().isEmpty(), "Список деталей має бути порожнім");
    }
}