
public abstract class Product {
	//instance variables
	private String name;
	private double price;
	private int quantity;
	private int itemNum;
	private boolean status;
	
	// default constructor
	public Product() {
		
		this.name = "Unknown";
		this.price = 0.0;
		this.quantity = 0;
		this.itemNum = 0;
		this.status = true;
		
	}
	
	// parameterized constructor
	public Product(int itemNum, String name, int quantity, double price ) {
		this.itemNum = itemNum;
		this.name = name;
		this.price = price;
		this.quantity = quantity;
		this.status= true;
	}
	
	// accessor and mutator methods
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	public int getItemNum() {
		return itemNum;
	}
	public void setItemNum(int itemNum) {
		this.itemNum = itemNum;
	}
	public boolean getStatus() {
		return status;
	}
	public void setStatus(boolean status) {
		this.status = status;
	}
	
	// instance methods
	public double getInventoryValue() {
		return price * quantity;
	}
	
	public void addStock(int quantity) {
	    if (!status) {
	        System.out.println("Cannot add stock. Product is discontinued.");
	        return;
	    }
	    this.quantity += quantity;
	}
	
	public void deductStock(int quantity) {
		//prevent negative stock
		if(this.quantity >= quantity) {
			this.quantity -= quantity;
		}
	}
	
	@Override
	public String toString() {
		return "Item number :" + this.itemNum + "\r\n"
				+ "Product name :" + this.name + "\r\n"
				+ "Quantity available: " + this.quantity + "\r\n"
				+ "Price (RM) : " + this.price + "\r\n"
				+ "Inventory value (RM): " + this.getInventoryValue()+"\r\n"
				+ "Product status : " + (status ? "Active" : "Discontinued")+ "\n";
	}
}
