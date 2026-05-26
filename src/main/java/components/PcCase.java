package components;

import com.google.gson.annotations.SerializedName;

public class PcCase extends ComputerComponent {

    @SerializedName("type")
    private String formFactor;

    @SerializedName("max_gpu_length")
    private int maxGpuLengthMm;

    @SerializedName("max_cooler_height")
    private int maxCpuCoolerHeightMm;

    public PcCase(String name, String manufacturer, double price, int powerConsumption, String formFactor, int maxGpuLengthMm, int maxCpuCoolerHeightMm) {
        super(name, manufacturer, price, powerConsumption);
        this.formFactor = formFactor;
        this.maxGpuLengthMm = maxGpuLengthMm;
        this.maxCpuCoolerHeightMm = maxCpuCoolerHeightMm;
    }

    public String getFormFactor() { return formFactor; }
    public int getMaxGpuLengthMm() { return maxGpuLengthMm; }
    public int getMaxCpuCoolerHeightMm() { return maxCpuCoolerHeightMm; }
}
