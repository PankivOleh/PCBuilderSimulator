package components;

import java.util.List;

public class SavedBuild {
    private int id;
    private String name;
    private double totalPrice;
    private int totalPower;
    private List<String> componentNames;

    public SavedBuild(int id, String name, double totalPrice, int totalPower, List<String> componentNames) {
        this.id = id;
        this.name = name;
        this.totalPrice = totalPrice;
        this.totalPower = totalPower;
        this.componentNames = componentNames;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getTotalPrice() { return totalPrice; }
    public int getTotalPower() { return totalPower; }
    public List<String> getComponentNames() { return componentNames; }
}