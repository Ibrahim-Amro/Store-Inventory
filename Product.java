/**
 *
 *
 * Small data class that represents one product in the inventory.
 * It only holds values and shows them using returns.
 *
 * <br>
 * This class keeps product data in one place so the model can load/store it
 * and the view can display it without mixing SQL or UI logic here.
 *
 * <ul>
 *   <li>Stores basic fields for a product (id, name, sku, quantity, price)</li>
 *   <li>Provides getters for displaying data in the table</li>
 * </ul>
 *
 * @author Ibraheem Amro
 * @version 1.0
 */
public class Product {

    // basic fields for each product in the inventory
    private int productId;
    private String name;
    private String sku;     // SKU is treated like a unique code in this project ( primary key in SQL ).
    private int quantity;
    private double price;

    /**
     * Constructor that sets everything at once.
     * Makes it easier when returning rows from the database.
     *
     * @param productId the product ID (usually from the database)
     * @param productName the product name
     * @param productSku the SKU code for the product
     * @param quantity current stock quantity
     * @param price product price
     */
    public Product(int productId, String productName, String productSku, int quantity, double price) {
        this.productId = productId;
        this.name = productName;       // kept names consistent with database fields
        this.sku = productSku;
        this.quantity = quantity;
        this.price = price;
    }

    // returning values the table needs

    /**
     * @return the product ID
     */
    public int getProductId() {
        return productId;
    }

    /**
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * @return the current stock quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * @return the product price
     */
    public double getPrice() {
        return price;
    }

    /**
     * Not required but helps a lot when logging or debugging.
     *
     * @return a short readable version of the product (name + sku)
     */
    @Override
    public String toString() {
        return name + " (" + sku + ")"; // quick readable representation
    }
}
