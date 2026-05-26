package enums;
import enums.SocketType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SocketTypeTest {

    @Test
    void testEnumValues() {
        SocketType[] actualValues = SocketType.values();
        assertEquals(17, actualValues.length, "Кількість значень Enum SocketType має дорівнювати 17");
        assertTrue(Arrays.asList(actualValues).contains(SocketType.AM4), "Масив має містити AM4");
        assertTrue(Arrays.asList(actualValues).contains(SocketType.AM5), "Масив має містити AM5");
        assertTrue(Arrays.asList(actualValues).contains(SocketType.LGA1700), "Масив має містити LGA1700");
    }

    @Test
    void testEnumValueOf() {
        assertEquals(SocketType.AM5, SocketType.valueOf("AM5"), "Рядок 'AM5' має повертати SocketType.AM5");
        assertEquals(SocketType.LGA1700, SocketType.valueOf("LGA1700"), "Рядок 'LGA1700' має повертати SocketType.LGA1700");
        assertEquals(SocketType.FM2, SocketType.valueOf("FM2"), "Рядок 'FM2' має повертати SocketType.FM2");
    }

    @Test
    void testEnumValueOf_Invalid() {
        assertThrows(IllegalArgumentException.class, () -> SocketType.valueOf("SOCKET_UNKNOWN"),
                "Неіснуюче значення має викликати IllegalArgumentException");
    }
}