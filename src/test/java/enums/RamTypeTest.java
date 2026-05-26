package enums;

import enums.RamType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RamTypeTest {

    @Test
    void testEnumValues() {
        RamType[] expectedValues = {RamType.DDR3, RamType.DDR4, RamType.DDR5};
        RamType[] actualValues = RamType.values();
        assertEquals(3, actualValues.length, "Кількість значень Enum має дорівнювати 3");
        assertArrayEquals(expectedValues, actualValues, "Усі константи мають бути на своїх місцях");
    }

    @Test
    void testEnumValueOf() {
        assertEquals(RamType.DDR3, RamType.valueOf("DDR3"), "Рядок 'DDR3' має повертати RamType.DDR30");
        assertEquals(RamType.DDR4, RamType.valueOf("DDR4"), "Рядок 'DDR4' має повертати RamType.DDR4");
        assertEquals(RamType.DDR5, RamType.valueOf("DDR5"), "Рядок 'DDR5' має повертати RamType.DDR5");
    }

    @Test
    void testEnumValueOf_Invalid() {
        assertThrows(IllegalArgumentException.class, () -> RamType.valueOf("DDR6"),
                "Неіснуюче значення має викликати IllegalArgumentException");
    }
}