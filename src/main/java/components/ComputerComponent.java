package components;

public abstract class ComputerComponent {
    private String name;
    private String manufacturer;
    private double price;
    private int powerConsumption; // у Ватах



    public ComputerComponent(String name, String manufacturer, double price, int powerConsumption) {
        this.name = name;
        this.manufacturer = manufacturer;
        this.price = price;
        this.powerConsumption = powerConsumption;
    }

    public double getPrice() { return price; }
    public int getPowerConsumption() { return powerConsumption; }
    public String getManufacturer() {
        return manufacturer;
    }
    public String getName() { return name; }
}