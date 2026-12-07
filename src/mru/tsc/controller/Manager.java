//Might delete this class. Depending if 
//we have time to communicate between here and 
//and StoreManager


//package mru.tsc.controller;
//
//import java.util.ArrayList;
//
//import javafx.collections.FXCollections;
//import javafx.collections.ObservableList;
//import javafx.event.ActionEvent;
//import javafx.fxml.FXML;
//import javafx.scene.control.Button;
//import javafx.scene.control.ListView;
//
//import mru.tsc.model.Toy;
//
//public class Manager {
//	
//	private final String FILE_PATH = "../res/toys.txt";
//	private ArrayList<Toy> toys;
//	private AppMenu appMenu;
//	    
//    public Manager() {
//        toys = new ArrayList<>();
////        appMenu = new AppMenu();
//        
//        StoreManager storeManager = new StoreManager();
//        storeManager.loadData();
//        
//    }
//    @FXML
//    private Button btnDisplay;
//
////    List View shows all the things in the arraylist. Like the console.
//    @FXML
//    private ListView<Toy> lvView;
//
//    @FXML
//    void btnHandler(ActionEvent event) {
////    	if event.getSource().equals(event){
////    		
////    	}
////    	Changing Arraylist to observable list so we can use it inside the listview
//    	ObservableList<Toy> t = FXCollections.observableArrayList(toys);
//    	lvView.getItems().addAll(t);
//    }
//
//}
