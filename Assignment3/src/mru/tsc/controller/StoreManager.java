package mru.tsc.controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

import mru.tsc.exceptions.InvalidPlayerCountException;
import mru.tsc.exceptions.NegativePriceException;
import mru.tsc.model.Animal;
import mru.tsc.model.BoardGame;
import mru.tsc.model.Figure;
import mru.tsc.model.Puzzle;
import mru.tsc.model.Toy;

/**
 * Controller for the Toy Store Company JavaFX GUI.
 * Coordinates the model (toy inventory loaded from res/toys.txt) and the
 * view (scene.fxml): searching and purchasing on the Home tab, adding a
 * new toy on the Add Toy tab, and removing a toy on the Remove Toy tab.
 * Also writes an activity log to res/app.log while the program runs.
 *
 * @author Megan Stokke, Ali Koussah, Manmeet Singh
 */
public class StoreManager {

    private final String FILE_PATH = "res/toys.txt";
    private final String LOG_PATH = "res/app.log";
    private ArrayList<Toy> toys;

    // ---------- Home tab ----------
    @FXML private RadioButton rbSerial;
    @FXML private RadioButton rbName;
    @FXML private RadioButton rbType;
    @FXML private TextField txtSearchSN;
    @FXML private TextField txtSearchName;
    @FXML private TextField txtSearchType;
    @FXML private Button btnSearch;
    @FXML private Button btnClear;
    @FXML private Button btnBuy;
    @FXML private Label lblHomeStatus;
    @FXML private ListView<Toy> lvView;

    // ---------- Add Toy tab ----------
    @FXML private ComboBox<String> cmbCategory;
    @FXML private TextField txtAddSN;
    @FXML private TextField txtAddName;
    @FXML private TextField txtAddBrand;
    @FXML private TextField txtAddPrice;
    @FXML private TextField txtAddCount;
    @FXML private TextField txtAddAge;
    @FXML private TextField txtClassification;
    @FXML private TextField txtMaterial;
    @FXML private TextField txtSize;
    @FXML private TextField txtPuzzleType;
    @FXML private TextField txtMinPlayers;
    @FXML private TextField txtMaxPlayers;
    @FXML private TextField txtDesigners;
    @FXML private Button btnSaveToy;
    @FXML private Label lblAddStatus;

    // ---------- Remove Toy tab ----------
    @FXML private TextField txtRemoveSN;
    @FXML private Button btnRemove;
    @FXML private Button btnShowRemove;
    @FXML private Label lblRemoveStatus;
    @FXML private ListView<Toy> lvRemoveView;

    /**
     * Constructs a new StoreManager and loads the existing inventory
     * from the data file.
     */
    public StoreManager() {
        toys = new ArrayList<>();
        loadData();
    }

    /**
     * Called by JavaFX after the FXML fields are injected. Populates the
     * category combo box and both list views with the full inventory.
     */
    @FXML
    public void initialize() {
        if (cmbCategory != null) {
            cmbCategory.setItems(FXCollections.observableArrayList("Figure", "Animal", "Puzzle", "BoardGame"));
            cmbCategory.setValue("Figure");
            handleCategoryChange(null);
        }
        refreshLists();
        log("Application started. " + toys.size() + " toys loaded.");
    }

    // ==================== GUI handlers ====================

    /** Searches the inventory using the selected radio button criteria. */
    @FXML
    void handleSearch(ActionEvent event) {
        ArrayList<Toy> results;
        if (rbName.isSelected()) {
            results = searchByName(txtSearchName.getText());
        } else if (rbType.isSelected()) {
            results = searchByType(txtSearchType.getText());
        } else {
            Toy found = findToyBySerialNumber(txtSearchSN.getText() == null ? "" : txtSearchSN.getText().trim());
            results = new ArrayList<>();
            if (found != null) {
                results.add(found);
            }
        }
        lvView.setItems(FXCollections.observableArrayList(results));
        lblHomeStatus.setText(results.size() + " toy(s) found.");
        log("Search performed. " + results.size() + " result(s).");
    }

    /** Clears the Home search fields and shows the full inventory again. */
    @FXML
    void handleClearSearch(ActionEvent event) {
        txtSearchSN.clear();
        txtSearchName.clear();
        txtSearchType.clear();
        rbSerial.setSelected(true);
        refreshLists();
        lblHomeStatus.setText("Search cleared. Showing all toys.");
    }

    /** Purchases the toy selected in the Home list view, if it is in stock. */
    @FXML
    void handleBuy(ActionEvent event) {
        Toy selected = lvView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblHomeStatus.setText("Select a toy from the list first.");
            return;
        }
        if (purchaseToy(selected)) {
            saveData();
            refreshLists();
            lblHomeStatus.setText("The Transaction Successfully Terminated! Bought: " + selected.getName());
            log("Purchased toy SN " + selected.getSerialNumber());
        } else {
            lblHomeStatus.setText("Error: This item is currently out of stock!");
            log("Purchase failed (out of stock) SN " + selected.getSerialNumber());
        }
    }

    /** Enables only the extra fields that belong to the chosen category. */
    @FXML
    void handleCategoryChange(ActionEvent event) {
        if (cmbCategory == null || cmbCategory.getValue() == null) {
            return;
        }
        String cat = cmbCategory.getValue();
        txtClassification.setDisable(!cat.equals("Figure"));
        txtMaterial.setDisable(!cat.equals("Animal"));
        txtSize.setDisable(!cat.equals("Animal"));
        txtPuzzleType.setDisable(!cat.equals("Puzzle"));
        txtMinPlayers.setDisable(!cat.equals("BoardGame"));
        txtMaxPlayers.setDisable(!cat.equals("BoardGame"));
        txtDesigners.setDisable(!cat.equals("BoardGame"));
    }

    /**
     * Validates the Add Toy form, creates the correct toy type using the
     * custom exceptions from Assignment 2, adds it to the inventory and
     * saves the data file.
     */
    @FXML
    void handleAddToy(ActionEvent event) {
        try {
            String sn = txtAddSN.getText().trim();
            String name = txtAddName.getText().trim();
            String brand = txtAddBrand.getText().trim();
            String age = txtAddAge.getText().trim();
            if (sn.isEmpty() || name.isEmpty() || brand.isEmpty() || age.isEmpty()) {
                lblAddStatus.setText("Error: Fill in Serial Number, Name, Brand and Age.");
                return;
            }
            if (sn.length() != 10) {
                lblAddStatus.setText("Error: Serial Number must be 10 digits.");
                return;
            }
            if (findToyBySerialNumber(sn) != null) {
                lblAddStatus.setText("Error: A toy with this Serial Number already exists.");
                return;
            }
            double price = Double.parseDouble(txtAddPrice.getText().trim());
            validatePrice(price);
            int count = Integer.parseInt(txtAddCount.getText().trim());
            if (count < 0) {
                lblAddStatus.setText("Error: Available count cannot be negative.");
                return;
            }
            String category = cmbCategory.getValue();
            if (!serialMatchesCategory(sn, category)) {
                lblAddStatus.setText("Error: Serial Number does not match category " + category
                        + ". Figure starts 0/1, Animal 2/3, Puzzle 4/5/6, BoardGame 7/8/9.");
                return;
            }
            Toy newToy = createToy(category, sn, name, brand, price, count, age,
                    txtClassification.getText().trim(), txtMaterial.getText().trim(), txtSize.getText().trim(),
                    txtPuzzleType.getText().trim(),
                    txtMinPlayers.getText().trim(), txtMaxPlayers.getText().trim(), txtDesigners.getText().trim());
            toys.add(newToy);
            saveData();
            refreshLists();
            lblAddStatus.setText("New Toy Added!");
            log("Added toy SN " + sn + " (" + category + ")");
        } catch (NumberFormatException e) {
            lblAddStatus.setText("Error: Price, Count and Player numbers must be numbers.");
        } catch (NegativePriceException | InvalidPlayerCountException e) {
            lblAddStatus.setText(e.getMessage() + " Try again.");
            log("Add toy rejected: " + e.getMessage());
        }
    }

    /** Clears all fields on the Add Toy tab. */
    @FXML
    void handleClearAdd(ActionEvent event) {
        txtAddSN.clear(); txtAddName.clear(); txtAddBrand.clear(); txtAddPrice.clear();
        txtAddCount.clear(); txtAddAge.clear(); txtClassification.clear(); txtMaterial.clear();
        txtSize.clear(); txtPuzzleType.clear(); txtMinPlayers.clear(); txtMaxPlayers.clear();
        txtDesigners.clear();
        lblAddStatus.setText("");
    }

    /** Shows the toy with the entered serial number in the Remove list view. */
    @FXML
    void handleShowRemoveToy(ActionEvent event) {
        Toy found = findToyBySerialNumber(txtRemoveSN.getText().trim());
        if (found == null) {
            lvRemoveView.setItems(FXCollections.observableArrayList());
            lblRemoveStatus.setText("No toy found with Serial Number: " + txtRemoveSN.getText().trim());
        } else {
            lvRemoveView.setItems(FXCollections.observableArrayList(found));
            lblRemoveStatus.setText("Found: " + found.getName() + ". Press Remove to delete it.");
        }
    }

    /** Removes the toy with the entered serial number and saves the data file. */
    @FXML
    void handleRemoveToy(ActionEvent event) {
        String sn = txtRemoveSN.getText().trim();
        if (removeToyBySerialNumber(sn)) {
            saveData();
            refreshLists();
            lblRemoveStatus.setText("Item Removed!");
            log("Removed toy SN " + sn);
        } else {
            lblRemoveStatus.setText("No toy found with Serial Number: " + sn);
        }
    }

    // ==================== Testable inventory logic ====================

    /**
     * Creates a toy of the given category, validating the price and, for
     * board games, the player counts.
     *
     * @throws NegativePriceException if the price is negative
     * @throws InvalidPlayerCountException if min players is greater than max players
     */
    public Toy createToy(String category, String sn, String name, String brand, double price, int count, String age,
                         String classification, String material, String size, String puzzleType,
                         String minPlayersText, String maxPlayersText, String designers)
            throws NegativePriceException, InvalidPlayerCountException {
        validatePrice(price);
        switch (category) {
            case "Figure":
                return new Figure(sn, name, brand, price, count, age, classification);
            case "Animal":
                return new Animal(sn, name, brand, price, count, age, material, size);
            case "Puzzle":
                return new Puzzle(sn, name, brand, price, count, age, puzzleType);
            case "BoardGame":
                int min = Integer.parseInt(minPlayersText);
                int max = Integer.parseInt(maxPlayersText);
                validatePlayerCount(min, max);
                return new BoardGame(sn, name, brand, price, count, age, min, max, designers);
            default:
                throw new IllegalArgumentException("Unknown category: " + category);
        }
    }

    /** @throws NegativePriceException if price is negative */
    public void validatePrice(double price) throws NegativePriceException {
        if (price < 0) {
            throw new NegativePriceException();
        }
    }

    /** @throws InvalidPlayerCountException if min is greater than max */
    public void validatePlayerCount(int min, int max) throws InvalidPlayerCountException {
        if (min > max) {
            throw new InvalidPlayerCountException();
        }
    }

    /** Checks a serial number's first digit against the expected category. */
    public boolean serialMatchesCategory(String sn, String category) {
        if (sn == null || sn.isEmpty()) {
            return false;
        }
        char d = sn.charAt(0);
        switch (category) {
            case "Figure": return d == '0' || d == '1';
            case "Animal": return d == '2' || d == '3';
            case "Puzzle": return d == '4' || d == '5' || d == '6';
            case "BoardGame": return d == '7' || d == '8' || d == '9';
            default: return false;
        }
    }

    /** Searches by partial, case-insensitive name. */
    public ArrayList<Toy> searchByName(String query) {
        ArrayList<Toy> results = new ArrayList<>();
        if (query == null) {
            return results;
        }
        String q = query.trim().toLowerCase();
        for (Toy toy : toys) {
            if (toy.getName().toLowerCase().contains(q)) {
                results.add(toy);
            }
        }
        return results;
    }

    /** Searches by toy type / category name, case-insensitive. */
    public ArrayList<Toy> searchByType(String query) {
        ArrayList<Toy> results = new ArrayList<>();
        if (query == null) {
            return results;
        }
        for (Toy toy : toys) {
            if (matchesToyType(toy, query.trim())) {
                results.add(toy);
            }
        }
        return results;
    }

    /**
     * Purchases a toy: decrements its available count if it is in stock.
     * @return true if the purchase happened, false if out of stock
     */
    public boolean purchaseToy(Toy toy) {
        if (toy != null && toy.getAvailableCount() > 0) {
            toy.decrementCount();
            return true;
        }
        return false;
    }

    /**
     * Removes the toy with the given serial number.
     * @return true if a toy was removed, false if none matched
     */
    public boolean removeToyBySerialNumber(String sn) {
        Toy found = findToyBySerialNumber(sn);
        if (found == null) {
            return false;
        }
        toys.remove(found);
        return true;
    }

    /** Finds a toy by its exact serial number, or returns null. */
    public Toy findToyBySerialNumber(String sn) {
        for (Toy toy : toys) {
            if (toy.getSerialNumber().equals(sn)) {
                return toy;
            }
        }
        return null;
    }

    private boolean matchesToyType(Toy toy, String typeName) {
        String normalized = typeName.replace(" ", "").toLowerCase();
        return toy.getClass().getSimpleName().toLowerCase().equals(normalized);
    }

    private void refreshLists() {
        if (lvView != null) {
            lvView.setItems(FXCollections.observableArrayList(toys));
        }
        if (lvRemoveView != null) {
            lvRemoveView.setItems(FXCollections.observableArrayList(toys));
        }
    }

    // ==================== File handling and logging ====================

    /**
     * Reads toy records from the data file and populates the inventory
     * based on the first digit of each serial number. Kept from
     * Assignment 2.
     */
    public void loadData() {
        File dbFile = new File(FILE_PATH);
        if (!dbFile.exists()) {
            return;
        }
        try (Scanner fileScanner = new Scanner(dbFile)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                String sn = parts[0].trim();
                String name = parts[1].trim();
                String brand = parts[2].trim();
                double price = Double.parseDouble(parts[3].trim());
                int availableCount = Integer.parseInt(parts[4].trim());
                String ageAppropriate = parts[5].trim();
                char firstDigit = sn.charAt(0);
                if (firstDigit == '0' || firstDigit == '1') {
                    toys.add(new Figure(sn, name, brand, price, availableCount, ageAppropriate, parts[6].trim()));
                } else if (firstDigit == '2' || firstDigit == '3') {
                    toys.add(new Animal(sn, name, brand, price, availableCount, ageAppropriate, parts[6].trim(), parts[7].trim()));
                } else if (firstDigit == '4' || firstDigit == '5' || firstDigit == '6') {
                    toys.add(new Puzzle(sn, name, brand, price, availableCount, ageAppropriate, parts[6].trim()));
                } else if (firstDigit == '7' || firstDigit == '8' || firstDigit == '9') {
                    String[] playerRange = parts[6].trim().split("-");
                    int minPlayers = Integer.parseInt(playerRange[0].trim());
                    int maxPlayers = Integer.parseInt(playerRange[1].trim());
                    toys.add(new BoardGame(sn, name, brand, price, availableCount, ageAppropriate, minPlayers, maxPlayers, parts[7].trim()));
                }
            }
        } catch (FileNotFoundException e) {
            log("Error loading file: " + e.getMessage());
        }
    }

    /** Writes all toys back to the data file in their required format. */
    public void saveData() {
        try (PrintWriter writer = new PrintWriter(new File(FILE_PATH))) {
            for (Toy toy : toys) {
                writer.println(toy.format());
            }
        } catch (FileNotFoundException e) {
            log("Error saving data: " + e.getMessage());
        }
    }

    /** Appends a timestamped entry to the application log file. */
    public void log(String message) {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (FileWriter writer = new FileWriter(LOG_PATH, true)) {
            writer.write("[" + stamp + "] " + message + System.lineSeparator());
        } catch (IOException e) {
            // Logging must never crash the application.
            System.err.println("Could not write log: " + e.getMessage());
        }
    }

    /** @return the full list of toys currently in inventory */
    public ArrayList<Toy> getToys() {
        return toys;
    }
}
