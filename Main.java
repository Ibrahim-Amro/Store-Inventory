import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 *
 *
 * This is the class that startys the JavaFX application.
 * This class is responsible for starting the UI and wiring together
 * the core MVC components at startup are here.
 *
 * <br>
 * It creates the {@code Model}, {@code View}, and {@code Controller},
 * connects them, and shows the main window to the user.
 *
 * <ul>
 *   <li>Initialises the MVC structure</li>
 *   <li>Registers basic UI actions</li>
 *   <li>Loads initial data on startup</li>
 * </ul>
 *
 * @author Ibraheem Amro
 * @version 1.0
 */
public class Main extends Application {

    /**
     * Called automatically by JavaFX once the application is ready to start.
     *
     * This method sets up the main window, connects the model, view,
     * and controller, and registers user interactions such as button clicks
     * and live search input.
     *
     * @param stage primary application window provided by JavaFX
     */
    @Override
    public void start(Stage stage) {

        // create the main MVC components
        Model model = new Model();
        View view = new View();
        Controller controller = new Controller();

        // connect references between model, view, and controller
        view.model = model;
        view.controller = controller;
        controller.model = model;
        controller.view = view;

        // button actions routed through the controller
        view.addBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                controller.addProduct();
            }
        });

        view.deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                controller.deleteSelected();
            }
        });

        view.changeQtyBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                controller.openChangeQtyTab();
            }
        });

        view.changePriceBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                controller.openChangePriceTab();
            }
        });

        view.refreshBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                controller.load();
            }
        });

        // live search updates results as the user types
        view.searchField.textProperty().addListener((observer, oldText, newText) -> {
            controller.search();
        });

        // load initial data so the table is populated on startup
        controller.load();

        // scene and window setup
        int width = 1100;
        int height = 560;
        Scene scene = new Scene(view, width, height);

        // optional stylesheet loading with safe fallback
        try {
            scene.getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
            );
        } catch (Exception error) {
            System.out.println("No CSS file found. Using default style.");
        }

        stage.setTitle("Store Inventory");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    /**
     * Standard Java entry method used to launch the JavaFX runtime.
     *
     * @param args command line arguments passed at startup
     */
    public static void main(String[] args) {
        launch(args);
    }
}
