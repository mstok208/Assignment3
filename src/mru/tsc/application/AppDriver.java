package mru.tsc.application;
	
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;
//import java.util.logging.Logger;

public class AppDriver extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {
			BorderPane root = (BorderPane)FXMLLoader.load(getClass().getResource("/mru/tsc/view/scene.fxml"));
			Scene scene = new Scene(root,400,400);
			scene.getStylesheets().add(getClass().getResource("/mru/tsc/view/application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
	//	private final static Logger LOGR = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
//	
//		LOGR.log(Level.INFO, "My first Log");
//		
//		Path dataFile = Path.of("res", "toys.txt");
//		StoreManager controller = new StoreManager(dataFile);
//		AppMenu view = new AppMenu();
//		view.start(controller);
}

}

