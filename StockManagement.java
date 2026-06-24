import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class StockManagement {
	
	public static void main(String[] args) {
		Scanner input = new Scanner(System.in);
		System.out.println("Welcome to the Stock Management System");
		System.out.println("[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))+ "]" );
		System.out.println();
		System.out.println("Member:");
		System.out.println("1. Leow Wei Ru");
		System.out.println("2. Raymond Lor Kim Kee");
		System.out.println("3. Tan Wei Yew");
		System.out.println("4. Tang Shi Yan");
		System.out.println();
		String fullName = getfullName(input);
		UserInfo user = new UserInfo(fullName);
		String userName = user.getName();
		String userID = user.getUserID();
		System.out.println();
		
		System.out.println("Hello, " + userName);
		int max = getMaxProducts(input);
		clearScreen();
				
		Product[] products = new Product[max];
		if (max > 0) {
			for(int i = 0; i < max;i++) { 
		        products[i] = addProduct(input);
		}
	}
		
		int menuChoice;
		
		do {
			displayInfo(userName);
			displayMenu();
			menuChoice = executeMenuChoice(input);
			
			if (menuChoice == 1) {
			    System.out.println("\n===== Product List =====");
			    for (int i = 0; i < products.length; i++) {
			        if (products[i] != null) {
			            System.out.println(products[i]);
			            System.out.println("----------------------------");
			        }
			    }
			}
			else if (menuChoice == 2) {
			    addStockToProduct(input, products);
			}
			else if (menuChoice == 3) {
			    deductStockFromProduct(input, products);
			}
			else if (menuChoice == 4) {
			    discontinueProduct(input, products);
			}

		} while (menuChoice != 0);
		
		clearScreen();
		System.out.println();
		System.out.println("==================================");
		System.out.println("         User Information         ");
		System.out.println("==================================");
		System.out.println("User Name : " + userName);
		System.out.println("User ID   : " + userID);
		System.out.println("==================================");
		System.out.println("Thank you for using the Stock Management System, GoodBye!");
		System.out.println("---------------------------------------------------------");
	}
	
	public static void clearScreen() {
	    for (int i = 0; i < 40; i++) {
	        System.out.println();
	    }
	}
	
	public static void displayInfo(String userName) {
		System.out.println();
		System.out.println("Hello, " + userName);
		System.out.println("What would you like to do today?" );
	}
	
	public static void displayMenu() {
		System.out.println();
		System.out.println("1. View products");
		System.out.println("2. Add stock");
		System.out.println("3. Deduct stock");
		System.out.println("4. Discontinue product");
		System.out.println("0. Exit");
		System.out.print("Please enter a menu option: ");
	}
	
	public static int executeMenuChoice(Scanner input) {
		int menuchoice;
		
		while (true) {
	        if (input.hasNextInt()) {
	            menuchoice = input.nextInt();
	            input.nextLine();

	            if (menuchoice >= 0 && menuchoice <= 4) {
	            	return menuchoice;
	            } 
	            else {
	                System.out.println("Invalid input! The value must between 0 to 4.");
	                System.out.print("Please enter a menu option: ");
	            }
	        } 
	        else {
	            System.out.println("Invalid input! Please enter a number.");
	            System.out.print("Please enter a menu option: ");
	            input.nextLine();
	        }
	    }
	}
	
	public static int getMaxProducts(Scanner input) {
	    int maxProducts;
	    
	    while (true) {
	        System.out.print("How many products would you like to add? (Enter 0 to exit): ");
	        
	        if (input.hasNextInt()) {
	            maxProducts = input.nextInt();
	            input.nextLine();

	            if (maxProducts >= 0) {
	                return maxProducts;
	            } else {
	                System.out.println("Invalid input! The value must be 0 or greater.");
	            }
	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }
	}
	
	public static String getfullName(Scanner input) {
		String userinputName;
		
		do {
		    System.out.print("Please enter your full name: ");
		    userinputName = input.nextLine().trim();

		    if (userinputName.matches("[a-zA-Z ]+")) {
		        break;
		    } else {
		        System.out.println("Invalid input! Name can only contain letters and spaces.");
		    }
		} while (true);
		
		return userinputName;
	}
	
	public static Product addProduct(Scanner input) {
	    System.out.println("\n===== Add New Product =====");

	    Class<?>[] productSubclasses = {TV.class, Refrigerator.class, CustomProduct.class};

	    System.out.println("Available product subclasses:");
	    for (int i = 0; i < productSubclasses.length; i++) {
	        System.out.println((i + 1) + ". " + productSubclasses[i].getSimpleName());
	    }

	    int choice;
	    while (true) {
	        System.out.print("Select product subclass: ");
	        if (input.hasNextInt()) {
	            choice = input.nextInt();
	            input.nextLine();

	            if (choice >= 1 && choice <= productSubclasses.length) {
	                break;
	            } else {
	                System.out.println("Invalid choice! Please select a valid subclass.");
	            }
	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }

	    Class<?> selectedSubclass = productSubclasses[choice - 1];

	    System.out.print("Item number: ");
	    int itemNum = input.nextInt();
	    input.nextLine();

	    System.out.print("Product name: ");
	    String name = input.nextLine();

	    System.out.print("Quantity: ");
	    int quantity = input.nextInt();

	    System.out.print("Price (RM): ");
	    double price = input.nextDouble();
	    input.nextLine();

	    if (selectedSubclass == TV.class) {
	        System.out.print("Screen type: ");
	        String screenType = input.nextLine();

	        System.out.print("Resolution: ");
	        String resolution = input.nextLine();

	        System.out.print("Display size: ");
	        String displaySize = input.nextLine();

	        System.out.println("TV added successfully!\n");
	        return new TV(itemNum, name, quantity, price, screenType, resolution, displaySize);

	    } else if (selectedSubclass == Refrigerator.class) {
	        System.out.print("Door design: ");
	        String doorDesign = input.nextLine();

	        System.out.print("Color: ");
	        String color = input.nextLine();

	        System.out.print("Capacity (Litres): ");
	        double capacity = input.nextDouble();
	        input.nextLine();

	        System.out.println("Refrigerator added successfully!\n");
	        return new Refrigerator(itemNum, name, doorDesign, color, capacity, quantity, price);

	    } else {
	        System.out.print("Enter custom product type: ");
	        String productType = input.nextLine();

	        System.out.print("How many attributes does this product have? ");
	        int numAttributes = input.nextInt();
	        input.nextLine();

	        String[] attributeNames = new String[numAttributes];
	        String[] attributeValues = new String[numAttributes];

	        for (int i = 0; i < numAttributes; i++) {
	            System.out.print("Enter attribute name " + (i + 1) + ": ");
	            attributeNames[i] = input.nextLine();

	            System.out.print("Enter attribute value " + (i + 1) + ": ");
	            attributeValues[i] = input.nextLine();
	        }

	        System.out.println("Custom product added successfully!\n");
	        return new CustomProduct(itemNum, name, quantity, price, productType, attributeNames, attributeValues);
	    }
	}
	
	public static void addStockToProduct(Scanner input, Product[] products) {
	    boolean hasProduct = false;

	    System.out.println("\n===== Add Stock =====");

	    for (int i = 0; i < products.length; i++) {
	        if (products[i] != null) {
	            hasProduct = true;
	            System.out.println((i + 1) + ". " + products[i].getName() +
	                               " (Item Number: " + products[i].getItemNum() + ")" +
	                               " | Current Quantity: " + products[i].getQuantity());
	        }
	    }

	    if (!hasProduct) {
	        System.out.println("No products available.");
	        return;
	    }

	    int choice;
	    while (true) {
	        System.out.print("Select product number to add stock: ");
	        if (input.hasNextInt()) {
	            choice = input.nextInt();
	            input.nextLine();

	            if (choice >= 1 && choice <= products.length && products[choice - 1] != null) {
	                break;
	            } else {
	                System.out.println("Invalid product selection.");
	            }
	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }
	    
	    Product selectedProduct = products[choice - 1];
	    
	    if (!selectedProduct.getStatus()) {
	        System.out.println("Cannot add stock. Product is discontinued.");
	        return;
	    }

	    int quantityToAdd;
	    while (true) {
	        System.out.print("Enter quantity to add: ");
	        if (input.hasNextInt()) {
	            quantityToAdd = input.nextInt();
	            input.nextLine();

	            if (quantityToAdd > 0) {
	                break;
	            } else {
	                System.out.println("Quantity must be greater than 0.");
	            }
	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }

	    products[choice - 1].addStock(quantityToAdd);
	    
	    System.out.println("=========================");
	    System.out.println("Stock added successfully!");
	    System.out.println("Updated quantity for " + products[choice - 1].getName() +
	                       ": " + products[choice - 1].getQuantity());
	}
	
	public static void deductStockFromProduct(Scanner input, Product[] products) {

	    boolean hasProduct = false;

	    System.out.println("\n===== Deduct Stock =====");

	    for (int i = 0; i < products.length; i++) {
	        if (products[i] != null) {
	            hasProduct = true;

	            System.out.println((i + 1) + ". " +
	                    products[i].getName() +
	                    " (" + products[i].getItemNum() + ")" +
	                    " | Current Quantity: " +
	                    products[i].getQuantity());
	        }
	    }

	    if (!hasProduct) {
	        System.out.println("No products available.");
	        return;
	    }

	    int choice;

	    while (true) {
	        System.out.print("Select product number to deduct stock: ");

	        if (input.hasNextInt()) {
	            choice = input.nextInt();
	            input.nextLine();

	            if (choice >= 1 && choice <= products.length && products[choice - 1] != null) {
	                break;
	            } else {
	                System.out.println("Invalid product selection.");
	            }
	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }

	    int quantityToDeduct;

	    while (true) {
	        System.out.print("Enter quantity to deduct: ");

	        if (input.hasNextInt()) {
	            quantityToDeduct = input.nextInt();
	            input.nextLine();

	            if (quantityToDeduct > 0) {
	                break;
	            } else {
	                System.out.println("Quantity must be greater than 0.");
	            }

	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }

	    Product selectedProduct = products[choice - 1];

	    if (selectedProduct.getQuantity() < quantityToDeduct) {
	        System.out.println("Not enough stock available.");
	    } else {
	        selectedProduct.deductStock(quantityToDeduct);
	        
		    System.out.println("=========================");
	        System.out.println("Stock deducted successfully!");
	        System.out.println("Updated quantity for "
	                + selectedProduct.getName()
	                + ": "
	                + selectedProduct.getQuantity());
	    }
	}
	
	public static void discontinueProduct(Scanner input, Product[] products) {

	    boolean hasProduct = false;

	    System.out.println("\n===== Discontinue Product =====");

	    for (int i = 0; i < products.length; i++) {
	        if (products[i] != null) {
	            hasProduct = true;

	            System.out.println((i + 1) + ". " +
	                    products[i].getName() +
	                    " (" + products[i].getItemNum() + ")" +
	                    " | Status: " +
	                    (products[i].getStatus() ? "Active" : "Discontinued"));
	        }
	    }

	    if (!hasProduct) {
	        System.out.println("No products available.");
	        return;
	    }

	    int choice;

	    while (true) {
	        System.out.print("Select product number to discontinue: ");

	        if (input.hasNextInt()) {
	            choice = input.nextInt();
	            input.nextLine();

	            if (choice >= 1 && choice <= products.length && products[choice - 1] != null) {
	                break;
	            } else {
	                System.out.println("Invalid product selection.");
	            }
	        } else {
	            System.out.println("Invalid input! Please enter a number.");
	            input.nextLine();
	        }
	    }

	    Product selectedProduct = products[choice - 1];

	    if (!selectedProduct.getStatus()) {
		    System.out.println("=====================================");
	        System.out.println("This product is already discontinued.");
	    } else {
	        selectedProduct.setStatus(false);
		    System.out.println("==================================");
	        System.out.println("Product discontinued successfully!");
	        System.out.println(selectedProduct.getName() + " is now Discontinued.");
	    }
	}
	
}