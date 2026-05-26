package components;

import com.google.gson.annotations.SerializedName;

public class CpuCooler extends ComputerComponent {

    @SerializedName("height")
    private int heightMm;

    @SerializedName("tdp_capacity")
    private int tdpCapacity;

    @SerializedName("is_water_cooled")
    private boolean isWaterCooled;

    public CpuCooler(String name, String manufacturer, double price, int powerConsumption, int heightMm, int tdpCapacity, boolean isWaterCooled) {
        super(name, manufacturer, price, powerConsumption);
        this.heightMm = heightMm;
        this.tdpCapacity = tdpCapacity;
        this.isWaterCooled = isWaterCooled;
    }

    public int getHeightMm() { return heightMm; }
    public int getTdpCapacity() { return tdpCapacity; }
    public boolean isWaterCooled() { return isWaterCooled; }
}