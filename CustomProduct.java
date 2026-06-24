public class CustomProduct extends Product {
    private String productType;
    private String[] attributeNames;
    private String[] attributeValues;

    public CustomProduct(int itemNum, String name, int quantity, double price,
                         String productType, String[] attributeNames, String[] attributeValues) {
        super(itemNum, name, quantity, price);
        this.productType = productType;
        this.attributeNames = attributeNames;
        this.attributeValues = attributeValues;
    }

    public String getProductType() {
        return productType;
    }

    public String[] getAttributeNames() {
        return attributeNames;
    }

    public String[] getAttributeValues() {
        return attributeValues;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public void setAttributeNames(String[] attributeNames) {
        this.attributeNames = attributeNames;
    }

    public void setAttributeValues(String[] attributeValues) {
        this.attributeValues = attributeValues;
    }

    public double calculateStockValue() {
        return getInventoryValue();
    }

    @Override
    public String toString() {
        String result = "Item number         : " + getItemNum() + "\n" +
                        "Product type        : " + productType + "\n" +
                        "Product name        : " + getName() + "\n";

        for (int i = 0; i < attributeNames.length; i++) {
            result += attributeNames[i] + " : " + attributeValues[i] + "\n";
        }

        result += "Quantity available  : " + getQuantity() + "\n" +
                  "Price (RM)          : " + getPrice() + "\n" +
                  "Inventory value (RM): " + calculateStockValue() + "\n" +
                  "Product status      : " + (getStatus() ? "Active" : "Discontinued");

        return result;
    }
}