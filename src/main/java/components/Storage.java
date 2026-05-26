package components;

import com.google.gson.annotations.SerializedName;

public class Storage extends ComputerComponent {
    @SerializedName("type")
    private String storageType;

    @SerializedName("capacity")
    private int capacityGB;

    public Storage(String name, String manufacturer, double price, int powerConsumption, String storageType, int capacityGB) {
        super(name, manufacturer, price, powerConsumption);
        this.storageType = storageType;
        this.capacityGB = capacityGB;
    }

    public String getStorageType() { return storageType; }
    public int getCapacityGB() { return capacityGB; }
}