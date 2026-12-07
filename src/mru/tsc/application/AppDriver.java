package mru.tsc.application;

import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

import javafx.application.Application;
import javafx.stage.Stage;
import mru.tsc.controller.StoreManager;
import mru.tsc.view.AppMenu;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;

public class AppDriver extends Application {
	private static final Logger LOGR = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

	@Override
	public void start(Stage primaryStage) {
		try {
			BorderPane root = (BorderPane) FXMLLoader.load(getClass().getResource("/mru/tsc/view/scene.fxml"));
			Scene scene = new Scene(root, 400, 400);
			scene.getStylesheets().add(getClass().getResource("/mru/tsc/view/application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}

	public void logger() throws IOException {

		ConsoleHandler consoleHandler = new ConsoleHandler();
		FileHandler fileHandler = new FileHandler("application.log", true);

		LOGR.addHandler(consoleHandler);
		LOGR.addHandler(fileHandler);

		LOGR.log(Level.INFO, "My first Log");
	}

}
