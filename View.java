import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/**
 * 
 *
 * Responsible for building and displaying the JavaFX user interface
 * for the inventory application.
 *
 * <br>
 * This class focuses only on layout and visual components.
 * It does not perform database operations or business logic.
 * User actions are forwarded to the {@code Controller},
 * and data shown in the UI comes from the {@code Model}.
 *
 * <ul>
 *   <li>Builds the main inventory screen</li>
 *   <li>Displays product data in a table</li>
 *   <li>Provides tabs for editing quantity and price</li>
 * </ul>
 *
 * @author Ibraheem Amro
 * @version 1.0
 */
public class View extends BorderPane {

    /**
     * References to model and controller.
     * These are assigned from {@code Main} to keep wiring simple.
     */
    public Model model;
    public Controller controller;

    /**
     * Table used to display products.
     * The observable list keeps the table updated automatically.
     */
    private final TableView<Product> table = new TableView<>();
    private final ObservableList<Product> items = FXCollections.observableArrayList();

    /**
     * Tab container.
     * The inventory tab is permanent, edit tabs are added when needed.
     */
    private final TabPane tabs = new TabPane();
    private final Tab inventoryTab = new Tab("Inventory");

    /**
     * Search field used for live filtering.
     */
    public final TextField searchField = new TextField();

    /**
     * Input fields used when adding a new product.
     */
    public final TextField nameField = new TextField();
    public final TextField skuField = new TextField();
    public final TextField qtyField = new TextField();
    public final TextField priceField = new TextField();

    /**
     * Buttons shown in the main UI.
     * Event handling is configured externally.
     */
    public final Button addBtn = new Button("Add Product");
    public final Button deleteBtn = new Button("Delete Selected");
    public final Button changeQtyBtn = new Button("Change Qty (Tab)");
    public final Button changePriceBtn = new Button("Change Price (Tab)");
    public final Button refreshBtn = new Button("Refresh");

    /**
     * Builds the complete JavaFX layout.
     *
     * Most of the work here is related to arranging controls,
     * setting spacing, and configuring table columns.
     * No application logic is handled inside this constructor.
     */
    public View() {

        setPadding(new Insets(10));

        /* Title area */
        Label titleLabel = new Label("Store Inventory Management");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        /* Search area */
        searchField.setPromptText("Search (name or SKU) ...");
        HBox searchBox = new HBox(10, new Label("Search:"), searchField);
        searchBox.setPadding(new Insets(0, 0, 5, 0));

        /* Add product section */
        Label addTitle = new Label("Add New Product");
        addTitle.setStyle("-fx-font-weight: bold;");

        nameField.setPromptText("Name");
        skuField.setPromptText("SKU (unique)");
        qtyField.setPromptText("Quantity");
        priceField.setPromptText("Price");

        HBox addBox = new HBox(10, nameField, skuField, qtyField, priceField, addBtn);
        VBox addArea = new VBox(8, addTitle, addBox);

        /* Manage product section */
        Label manageTitle = new Label("Manage Selected Product");
        manageTitle.setStyle("-fx-font-weight: bold;");

        HBox buttonsBox = new HBox(10, changeQtyBtn, changePriceBtn, deleteBtn, refreshBtn);
        VBox manageArea = new VBox(8, manageTitle, buttonsBox);

        /* Top panel container */
        VBox topBox = new VBox(12, titleLabel, searchBox, addArea, new Separator(), manageArea);
        topBox.setPadding(new Insets(15));
        topBox.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8;");

        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-background-radius: 6;");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 6;");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 6;");

        /* Table setup */
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("""
            -fx-table-cell-border-color: transparent;
            -fx-selection-bar: #d6eaff;
            -fx-selection-bar-non-focused: #eaf3ff;
        """);

        TableColumn<Product, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> skuColumn = new TableColumn<>("SKU");
        skuColumn.setCellValueFactory(new PropertyValueFactory<>("sku"));

        TableColumn<Product, Integer> qtyColumn = new TableColumn<>("Qty");
        qtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyColumn.setStyle("-fx-alignment: CENTER;");

        TableColumn<Product, Double> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setStyle("-fx-alignment: CENTER-RIGHT;");

        /*
         * Formats price values for display.
         * Includes a simple guard to avoid rendering issues on refresh.
         */
        priceColumn.setCellFactory(col -> new TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);

                if (empty) {
                    setText("");
                    return;
                }

                if (price == null) {
                    setText("");
                } else {
                    setText(String.format("£%.2f", price));
                }
            }
        });

        table.getColumns().setAll(nameColumn, skuColumn, qtyColumn, priceColumn);

        /* Inventory tab */
        BorderPane inventoryPane = new BorderPane();
        inventoryPane.setTop(topBox);
        inventoryPane.setCenter(table);
        inventoryPane.setPadding(new Insets(10));

        inventoryTab.setClosable(false);
        inventoryTab.setContent(inventoryPane);

        tabs.getTabs().add(inventoryTab);
        setCenter(tabs);
    }

    /**
     * Replaces the table contents with a new list of products.
     *
     * @param products list of products to display
     */
    public void setProducts(java.util.List<Product> products) {
        items.setAll(products);
    }

    /**
     * Returns the currently selected product.
     *
     * @return selected product or null if nothing is selected
     */
    public Product getSelected() {
        return table.getSelectionModel().getSelectedItem();
    }

    /**
     * Clears all input fields used for adding a product.
     */
    public void clearAddForm() {
        nameField.clear();
        skuField.clear();
        qtyField.clear();
        priceField.clear();
    }

    /**
     * Opens a tab allowing the quantity of a product to be changed.
     *
     * @param product product whose quantity will be edited
     */
    public void openChangeQtyTab(Product product) {

        Tab tab = new Tab("Change Qty: " + product.getSku());
        tab.setClosable(true);

        TextField newQtyField = new TextField();
        newQtyField.setPromptText("New quantity (e.g. 10)");

        Button saveBtn = new Button("Save");
        Button closeBtn = new Button("Close");

        saveBtn.setOnAction(event -> controller.saveNewQuantity(product, newQtyField.getText()));
        closeBtn.setOnAction(event -> tabs.getTabs().remove(tab));

        VBox layout = new VBox(
                10,
                new Label("Product: " + product.getName() + " (" + product.getSku() + ")"),
                new Label("Current qty: " + product.getQuantity()),
                new Label("Enter new quantity:"),
                newQtyField,
                new HBox(10, saveBtn, closeBtn)
        );
        layout.setPadding(new Insets(15));

        tab.setContent(layout);
        tabs.getTabs().add(tab);
        tabs.getSelectionModel().select(tab);
    }

    /**
     * Opens a tab allowing the price of a product to be changed.
     *
     * @param product product whose price will be edited
     */
    public void openChangePriceTab(Product product) {

        Tab tab = new Tab("Change Price: " + product.getSku());
        tab.setClosable(true);

        TextField newPriceField = new TextField();
        newPriceField.setPromptText("New price (e.g. 4.99)");

        Button saveBtn = new Button("Save");
        Button closeBtn = new Button("Close");

        saveBtn.setOnAction(event -> controller.saveNewPrice(product, newPriceField.getText()));
        closeBtn.setOnAction(event -> tabs.getTabs().remove(tab));

        VBox layout = new VBox(
                10,
                new Label("Product: " + product.getName() + " (" + product.getSku() + ")"),
                new Label(String.format("Current price: £%.2f", product.getPrice())),
                new Label("Enter new price:"),
                newPriceField,
                new HBox(10, saveBtn, closeBtn)
        );
        layout.setPadding(new Insets(15));

        tab.setContent(layout);
        tabs.getTabs().add(tab);
        tabs.getSelectionModel().select(tab);
    }

    /**
     * Closes the active tab if it is not the inventory tab.
     */
    public void closeCurrentTabIfNotInventory() {
        Tab selectedTab = tabs.getSelectionModel().getSelectedItem();
        if (selectedTab != null && selectedTab != inventoryTab) {
            tabs.getTabs().remove(selectedTab);
            tabs.getSelectionModel().select(inventoryTab);
        }
    }

    /**
     * Displays an error dialog.
     *
     * @param msg message shown to the user
     */
    public void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    /**
     * Displays an information dialog.
     *
     * @param msg message shown to the user
     */
    public void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
