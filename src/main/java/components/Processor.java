package components;

import com.google.gson.annotations.SerializedName;
import enums.SocketType;

public class Processor extends ComputerComponent {
    @SerializedName("socket")
    private SocketType socketType;

    private int coreCount;
    private double coreClock;
    private double boostClock;

    public Processor(String name, String manufacturer, double price, int powerConsumption, SocketType socketType, int coreCount, double coreClock, double boostClock) {
        super(name, manufacturer, price, powerConsumption);
        this.socketType = socketType;
        this.coreCount = coreCount;
        this.coreClock = coreClock;
        this.boostClock = boostClock;
    }

    public SocketType getSocketType() { return socketType; }
    public int getCoreCount() { return coreCount; }
    public double getCoreClock() { return coreClock; }
    public double getBoostClock() { return boostClock; }
}