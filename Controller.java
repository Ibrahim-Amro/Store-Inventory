import java.util.ArrayList;
import java.util.List;

/**
 * 
 * Coordinates communication between the {@code View} and the {@code Model}.
 * It reacts to user actions coming from the UI and decides which model
 * operations to call, then updates the view accordingly.
 *
 * <br>
 * This class keeps application logic in one place so the view stays focused
 * on layout and the model stays focused on data access.
 *
 * <ul>
 *   <li>Handles user actions</li>
 *   <li>Validates input from the UI</li>
 *   <li>Triggers model updates and refreshes the view</li>
 * </ul>
 *
 * @author Ibraheem Amro
 * @version 1.0
 */
public class Controller {

    /**
     * Model reference.
     * Assigned from {@code Main} during application startup.
     */
    public Model model;

    /**
     * View reference.
     * Assigned from {@code Main} during application startup.
     */
    public View view;

    /**
     * Loads all products from the database and updates the table view.
     * This method is used frequently to keep the UI in sync with the data.
     */
    public void load() {

        try {
            view.setProducts(model.getAllProducts());
        } catch (RuntimeException error) {
            view.showError(error.getMessage());
        }
    }

    /**
     * Filters products based on the search field text.
     *
     * Filtering is done in Java rather than SQL since the dataset
     * is small and this keeps the logic simple.
     */
    public void search() {

        try {
            String searchText = view.searchField.getText();

            if (searchText == null) {
                searchText = "";
            }

            searchText = searchText.trim().toLowerCase();

            List<Product> allProducts = model.getAllProducts();

            if (searchText.equals("")) {
                view.setProducts(allProducts);
                return;
            }

            List<Product> filteredProducts = new ArrayList<>();

            for (int index = 0; index < allProducts.size(); index++) {
                Product product = allProducts.get(index);

                String nameLower =
                        product.getName() != null ? product.getName().toLowerCase() : "";
                String skuLower =
                        product.getSku() != null ? product.getSku().toLowerCase() : "";

                if (nameLower.contains(searchText) || skuLower.contains(searchText)) {
                    filteredProducts.add(product);
                }
            }

            view.setProducts(filteredProducts);

        } catch (RuntimeException error) {
            view.showError(error.getMessage());
        }
    }

    /**
     * Adds a new product after performing basic input checks.
     * Validation is kept here so UI code stays simple.
     */
    public void addProduct() {

        try {
            String productName = view.nameField.getText();
            String productSku = view.skuField.getText();
            String qtyInput = view.qtyField.getText();
            String priceInput = view.priceField.getText();

            if (productName == null) productName = "";
            if (productSku == null) productSku = "";
            if (qtyInput == null) qtyInput = "";
            if (priceInput == null) priceInput = "";

            productName = productName.trim();
            productSku = productSku.trim();
            qtyInput = qtyInput.trim();
            priceInput = priceInput.trim();

            if (productName.equals("") || productSku.equals("")) {
                view.showError("Name and SKU are required.");
                return;
            }

            int quantity = Integer.parseInt(qtyInput);
            double unitPrice = Double.parseDouble(priceInput);

            if (quantity < 0 || unitPrice < 0) {
                view.showError("Quantity and price must be >= 0.");
                return;
            }

            model.addProduct(productName, productSku, quantity, unitPrice);

            view.clearAddForm();
            load();

        } catch (NumberFormatException inputError) {
            view.showError("Quantity must be a whole number and price must be a number.");
        } catch (RuntimeException error) {
            view.showError(error.getMessage());
        }
    }

    /**
     * Deletes the currently selected product from the table.
     */
    public void deleteSelected() {

        Product selectedProduct = view.getSelected();

        if (selectedProduct == null) {
            view.showError("Select a product first.");
            return;
        }

        try {
            model.deleteProduct(selectedProduct.getProductId());
            load();
        } catch (RuntimeException error) {
            view.showError(error.getMessage());
        }
    }

    /**
     * Opens the quantity edit tab for the selected product.
     */
    public void openChangeQtyTab() {

        Product selectedProduct = view.getSelected();

        if (selectedProduct == null) {
            view.showError("Select a product first.");
            return;
        }

        view.openChangeQtyTab(selectedProduct);
    }

    /**
     * Opens the price edit tab for the selected product.
     */
    public void openChangePriceTab() {

        Product selectedProduct = view.getSelected();

        if (selectedProduct == null) {
            view.showError("Select a product first.");
            return;
        }

        view.openChangePriceTab(selectedProduct);
    }

    /**
     * Saves a new quantity value for a product.
     *
     * The model expects a change amount rather than a full quantity,
     * so the difference is calculated here.
     *
     * @param product product being updated
     * @param qtyInput quantity entered by the user
     */
    public void saveNewQuantity(Product product, String qtyInput) {

        try {
            if (qtyInput == null) qtyInput = "";
            qtyInput = qtyInput.trim();

            int newQuantity = Integer.parseInt(qtyInput);

            if (newQuantity < 0) {
                view.showError("Quantity must be >= 0.");
                return;
            }

            int change = newQuantity - product.getQuantity();

            model.adjustQuantity(product.getProductId(), change);

            load();
            view.closeCurrentTabIfNotInventory();
            view.showInfo("Quantity updated.");

        } catch (NumberFormatException numberError) {
            view.showError("Enter a valid integer quantity.");
        } catch (RuntimeException error) {
            view.showError(error.getMessage());
        }
    }

    /**
     * Saves a new price value for a product.
     *
     * @param product product being updated
     * @param priceInput price entered by the user
     */
    public void saveNewPrice(Product product, String priceInput) {

        try {
            if (priceInput == null) priceInput = "";
            priceInput = priceInput.trim();

            double newPriceValue = Double.parseDouble(priceInput);

            if (newPriceValue < 0) {
                view.showError("Price must be >= 0.");
                return;
            }

            model.updatePrice(product.getProductId(), newPriceValue);

            load();
            view.closeCurrentTabIfNotInventory();
            view.showInfo("Price updated.");

        } catch (NumberFormatException numberError) {
            view.showError("Enter a valid number price.");
        } catch (RuntimeException error) {
            view.showError(error.getMessage());
        }
    }
}
