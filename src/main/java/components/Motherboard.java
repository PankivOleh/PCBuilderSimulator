package components;
import enums.RamType;
import enums.SocketType;

public class Motherboard extends ComputerComponent {
    private SocketType socketType;
    private RamType supportedRamType;
    private int ramSlots;
    private int sataPorts;
    private int m2Slots;

    public Motherboard(String name, String manufacturer, double price, int powerConsumption,
                       SocketType socketType, RamType supportedRamType,
                       int ramSlots, int sataPorts, int m2Slots) {
        super(name, manufacturer, price, powerConsumption);
        this.socketType = socketType;
        this.supportedRamType = supportedRamType;
        this.ramSlots = ramSlots;
        this.sataPorts = sataPorts;
        this.m2Slots = m2Slots;
    }

    public SocketType getSocketType() { return socketType; }
    public RamType getSupportedRamType() { return supportedRamType; }
    public int getRamSlots() { return ramSlots; }
    public int getSataPorts() { return sataPorts; }
    public int getM2Slots() { return m2Slots; }
}