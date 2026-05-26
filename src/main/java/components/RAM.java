package components;

import com.google.gson.annotations.SerializedName;
import enums.RamType;

public class RAM extends ComputerComponent {
    @SerializedName("memoryType")
    private RamType ramType;

    @SerializedName("capacity")
    private int capacityGB;

    @SerializedName("speed")
    private int frequency;

    public RAM(String name, String manufacturer, double price, int powerConsumption, RamType ramType, int capacityGB, int frequency) {
        super(name, manufacturer, price, powerConsumption);
        this.ramType = ramType;
        this.capacityGB = capacityGB;
        this.frequency = frequency;
    }

    public RamType getRamType() { return ramType; }
    public int getCapacityGB() { return capacityGB; }
    public int getFrequency() { return frequency; }
}