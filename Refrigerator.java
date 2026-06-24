//Refrigerator class is a subclass of Product
public class Refrigerator extends Product {
    private String doorDesign;
    private String color;
    private double capacity;

// Parameterized constructor
    public Refrigerator(int itemNumber, String name, String doorDesign, String color, double capacity, int quantity, double price) {
    	// Initialize Refrigerator specific attributes
        super(itemNumber, name, quantity, price);
        this.doorDesign = doorDesign;
        this.color = color;
        this.capacity = capacity;
    }
    //Get Method
    public String getDoorDesign() {
        return doorDesign;
    }

    public String getColor() {
        return color;
    }
    
    public double getCapacity() {
        return capacity;
    }
   //Set Method 
    public void setDoorDesign(String doorDesign) {
        this.doorDesign = doorDesign;
    }


    public void setColor(String color) {
        this.color = color;
    }

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }
 // Method to calculate total inventory value for the refrigerator
    public double calculateStockValue() {
        return getPrice() * getQuantity();
    }
 // Override toString() method to display refrigerator details
    @Override
    public String toString() {
    	return "Item number       : " + getItemNum() +
    			"\nProduct name      : " + getName() +
               "\nDoor design       : " + doorDesign +
               "\nColor             : " + color +
               "\nCapacity (in Litres) : " + capacity +
               "\nQuantity available: " + getQuantity() +
               "\nPrice (RM)        : " + getPrice() +
               "\nInventory value (RM)  : " + calculateStockValue() +
               "\nProduct status    : " + (getStatus() ? "Active" : "Discontinued");
    }
}

