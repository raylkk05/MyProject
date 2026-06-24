public class TV extends Product {

	private String screenType;
	private String resolution;
	private String displaySize;

	//Parameterized constructor
	public TV(int itemNum, String name, int quantity, double price,
	          String screenType, String resolution, String displaySize) {
		
		super(itemNum, name, quantity, price);
		this.screenType = screenType;
		this.resolution = resolution;
		this.displaySize = displaySize;
		
	}
	
	//getters
	public String getScreenType() {
		return screenType;
	}
	
	public String getResolution() {
		return resolution;
	}
	
	public String getDisplaySize() {
		return displaySize;
	}

	//setters
	public void setScreenType(String screenType) {
		this.screenType = screenType;
	}

	public void setResolution(String resolution) {
		this.resolution = resolution;
	}

	public void setDisplaySize(String displaySize) {
		this.displaySize = displaySize;
	}
	
	public double calculateStockValue() {
		return getInventoryValue();
	}
	
	@Override
	public String toString() {
		return "Item number         : " + getItemNum() + "\n" +
	           "Product name        : " + getName() + "\n" +
			   "Screen type         : " + screenType + "\n" +
			   "Resolution          : " + resolution + "\n" +
			   "Display size        : " + displaySize + "\n" +
			   "Quantity available  : " + getQuantity() + "\n" +
			   "Price (RM)          : " + getPrice() + "\n" +
			   "Inventory value (RM): " + calculateStockValue() + "\n" +
			   "Product status      : " + (getStatus()? "Active" : "Discontinued");
	}
	
}
