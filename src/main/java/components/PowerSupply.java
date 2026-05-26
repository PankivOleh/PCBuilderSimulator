package components;

public class PowerSupply extends ComputerComponent {
    private int wattage;
    private String efficiencyRating;
    private boolean isModular;

    public PowerSupply(String name, String manufacturer, double price, int powerConsumption, int wattage, String efficiencyRating, boolean isModular) {
        super(name, manufacturer, price, powerConsumption);
        this.wattage = wattage;
        this.efficiencyRating = efficiencyRating;
        this.isModular = isModular;
    }

    public int getWattage() { return wattage; }
    public String getEfficiencyRating() { return efficiencyRating; }
    public boolean isModular() { return isModular; }
}