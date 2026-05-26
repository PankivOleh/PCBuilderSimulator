package gui;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

class LauncherTest {

    @Test
    void testMainMethodCallsMainApp() {
        String[] args = {"arg1", "arg2"};

        try (MockedStatic<MainApp> mockedMainApp = mockStatic(MainApp.class)) {
            Launcher.main(args);
            mockedMainApp.verify(() -> MainApp.main(args), times(1));
        }
    }

    @Test
    void testLauncherInstantiation() {
        Launcher launcher = new Launcher();
        org.junit.jupiter.api.Assertions.assertNotNull(launcher, "Конструктор Launcher має працювати");
    }
}