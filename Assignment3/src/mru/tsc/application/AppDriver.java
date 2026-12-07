package mru.tsc.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Application entry point for the Toy Store Company GUI.
 * Loads the JavaFX scene defined in scene.fxml and shows the main window.
 *
 * @author Megan Stokke, Ali Koussah, Manmeet Singh
 */
public class AppDriver extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/mru/tsc/view/scene.fxml"));
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/mru/tsc/view/application.css").toExternalForm());
            primaryStage.setTitle("Toy Store Company");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
