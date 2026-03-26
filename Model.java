import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 *
 * Acts as the data access layer for {@code Product} records.
 * All database interaction related to products is handled here,
 * such as loading, inserting, updating, and deleting rows.
 *
 * <br>
 * The class keeps SQL logic away from the UI and controller layers,
 * which helps keep responsibilities separated and easier to manage.
 *
 * <ul>
 *   <li>Reads product data from the database</li>
 *   <li>Writes changes back to the products table</li>
 *   <li>Handles basic error wrapping for database failures</li>
 * </ul>
 *
 * @author Ibraheem Amro
 * @version 1.0
 */
public class Model {

    /**
     * Debug flag used to control console output during development.
     * This allows logging to be enabled without removing print calls.
     */
    private static final boolean DEBUG = true; // this is a toggle, false/true for launching the debug console

    /**
     * Prints debug messages only when debugging is enabled.
     * Keeps console output readable during normal runs.
     *
     * @param message text to be printed
     */
    private void debug(String message) {
        if (DEBUG) {
            System.out.println(message);
        }
    }

    /**
     * Safely closes database related resources.
     * Any exception during closing is ignored since cleanup
     * should not interrupt application flow.
     *
     * @param thing resource to close, such as a {@code ResultSet} or {@code Connection}
     */
    private void closeQuietly(AutoCloseable thing) {
        try {
            if (thing != null) {
                thing.close();
            }
        } catch (Exception ignored) {
            // cleanup errors are ignored intentionally
        }
    }

    /**
     * Loads all products from the database.
     *
     * Each row from the products table is mapped to a {@code Product}
     * object and returned as a list ordered by name.
     *
     * @return list containing all products in the database
     * @throws RuntimeException if a database error occurs while reading data
     */
    public List<Product> getAllProducts() {

        List<Product> products = new ArrayList<Product>();
        String sql = "SELECT product_id, name, sku, quantity, price FROM products ORDER BY name";

        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet results = null;

        try {
            debug("Loading products...");
            debug("SQL: " + sql);

            connection = DBConnection.getConnection();
            statement = connection.prepareStatement(sql);
            results = statement.executeQuery();

            while (results.next()) {

                int id = results.getInt("product_id");
                String name = results.getString("name");
                String sku = results.getString("sku");
                int qty = results.getInt("quantity");
                double price = results.getDouble("price");

                // helpful output while testing data flow
                debug("got -> " + id + " / " + name + " / " + sku);

                Product p = new Product(id, name, sku, qty, price);
                products.add(p);
            }

            debug("Done. total = " + products.size());
            return products;

        } catch (SQLException e) {
            debug("Problem while loading products");
            e.printStackTrace();
            throw new RuntimeException("Couldn't load products.", e);
        } finally {
            closeQuietly(results);
            closeQuietly(statement);
            closeQuietly(connection);
        }
    }

    /**
     * Inserts a new product into the database.
     *
     * The method creates a single row using the provided values
     * and relies on the database to handle primary key generation.
     *
     * @param name product name
     * @param sku product stock keeping unit
     * @param quantity initial stock quantity
     * @param price product price
     * @throws RuntimeException if the insert operation fails
     */
    public void addProduct(String name, String sku, int quantity, double price) {

        String sql = "INSERT INTO products (name, sku, quantity, price) VALUES (?, ?, ?, ?)";

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            debug("Adding product...");
            debug("name=" + name + ", sku=" + sku + ", qty=" + quantity + ", price=" + price);

            connection = DBConnection.getConnection();
            statement = connection.prepareStatement(sql);

            statement.setString(1, name);
            statement.setString(2, sku);
            statement.setInt(3, quantity);
            statement.setDouble(4, price);

            int rows = statement.executeUpdate();
            debug("Insert rows affected = " + rows);

        } catch (SQLException e) {
            debug("Add failed: " + e.getMessage());
            throw new RuntimeException("Add failed: " + e.getMessage());
        } finally {
            closeQuietly(statement);
            closeQuietly(connection);
        }
    }

    /**
     * Removes a product from the database using its identifier.
     *
     * If the id does not exist, the operation completes with
     * zero affected rows and no exception is thrown.
     *
     * @param productId identifier of the product to remove
     */
    public void deleteProduct(int productId) {

        String sql = "DELETE FROM products WHERE product_id=?";

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            debug("Deleting product id=" + productId);

            connection = DBConnection.getConnection();
            statement = connection.prepareStatement(sql);

            statement.setInt(1, productId);
            int rows = statement.executeUpdate();

            debug("Delete rows affected = " + rows);

        } catch (SQLException e) {
            debug("Delete problem");
            e.printStackTrace();
        } finally {
            closeQuietly(statement);
            closeQuietly(connection);
        }
    }

    /**
     * Updates the price of an existing product.
     *
     * Only the price column is modified, leaving all other
     * product fields unchanged.
     *
     * @param productId identifier of the product
     * @param newPrice updated price value
     * @throws RuntimeException if the update fails
     */
    public void updatePrice(int productId, double newPrice) {

        String sql = "UPDATE products SET price=? WHERE product_id=?";

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            debug("Updating price...");
            debug("id=" + productId + " newPrice=" + newPrice);

            connection = DBConnection.getConnection();
            statement = connection.prepareStatement(sql);

            statement.setDouble(1, newPrice);
            statement.setInt(2, productId);

            int rows = statement.executeUpdate();
            debug("Update rows affected = " + rows);

        } catch (SQLException e) {
            debug("Update price failed: " + e.getMessage());
            throw new RuntimeException("Update price failed.", e);
        } finally {
            closeQuietly(statement);
            closeQuietly(connection);
        }
    }

    /**
     * Adjusts product quantity by applying a change value.
     *
     * The value can increase or decrease stock depending
     * on whether the delta is positive or negative.
     *
     * @param productId identifier of the product
     * @param delta amount to change quantity by
     * @throws RuntimeException if quantity update fails
     */
    public void adjustQuantity(int productId, int delta) {

        String sql = "UPDATE products SET quantity = quantity + ? WHERE product_id=?";

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            debug("Adjusting quantity...");
            debug("id=" + productId + " delta=" + delta);

            connection = DBConnection.getConnection();
            statement = connection.prepareStatement(sql);

            statement.setInt(1, delta);
            statement.setInt(2, productId);

            int rows = statement.executeUpdate();
            debug("Qty update rows affected = " + rows);

        } catch (SQLException e) {
            debug("Qty update failed: " + e.getMessage());
            throw new RuntimeException("Couldn't update quantity: " + e.getMessage());
        } finally {
            closeQuietly(statement);
            closeQuietly(connection);
        }
    }
}
