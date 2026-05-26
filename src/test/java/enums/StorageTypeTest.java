package enums;
import enums.StorageType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class StorageTypeTest {

    @Test
    void testEnumValues() {
        StorageType[] expectedValues = {StorageType.HDD_SATA, StorageType.SSD_SATA, StorageType.NVME_M2};
        StorageType[] actualValues = StorageType.values();
        //перевіряємо загальну кількість констант
        assertEquals(3, actualValues.length, "Кількість значень Enum StorageType має дорівнювати 3");

        //перевіряємо, чи всі значення збігаються і знаходяться на своїх місцях
        assertArrayEquals(expectedValues, actualValues, "Усі константи мають бути на своїх місцях");
    }

    @Test
    void testEnumValueOf() {
        //перевіряємо коректність парсингу рядків у Enum
        assertEquals(StorageType.HDD_SATA, StorageType.valueOf("HDD_SATA"), "Рядок 'HDD_SATA' має повертати StorageType.HDD_SATA");
        assertEquals(StorageType.SSD_SATA, StorageType.valueOf("SSD_SATA"), "Рядок 'SSD_SATA' має повертати StorageType.SSD_SATA");
        assertEquals(StorageType.NVME_M2, StorageType.valueOf("NVME_M2"), "Рядок 'NVME_M2' має повертати StorageType.NVME_M2");
    }

    @Test
    void testEnumValueOf_Invalid() {
        //перевіряємо, що передача неправильного рядка викидає виняток
        assertThrows(IllegalArgumentException.class, () -> StorageType.valueOf("FLOPPY_DISK"),
                "Неіснуюче значення має викликати IllegalArgumentException");
    }
}