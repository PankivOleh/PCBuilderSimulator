package components;

public class GraphicsCard extends ComputerComponent {
    private int vramGB;
    private int lengthMm;

    public GraphicsCard(String name, String manufacturer, double price, int powerConsumption, int vramGB, int lengthMm) {
        super(name, manufacturer, price, powerConsumption);
        this.vramGB = vramGB;
        this.lengthMm = lengthMm;
    }
    public int getVramGB() { return vramGB; }
    public int getLengthMm() { return lengthMm; }

}