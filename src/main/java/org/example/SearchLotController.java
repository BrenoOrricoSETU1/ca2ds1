package org.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class SearchLotController {

    // Shown in the type box when the user doesn't want to filter by type
    private static final String ANY_TYPE = "Any";

    // Sort options. The index of each option is used in applySort()
    private static final String[] SORT_OPTIONS = {
            "Title (A-Z)",
            "Title (Z-A)",
            "Year (oldest first)",
            "Year (newest first)",
            "Type (A-Z)",
            "Price (low to high)",
            "Price (high to low)"
    };

    @FXML
    private Button backButton;

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<String> typeComboBox;

    @FXML
    private TextField yearField;

    @FXML
    private TextField keywordField;

    @FXML
    private ComboBox<String> sortComboBox;

    @FXML
    private Label feedbackLabel;

    @FXML
    private TableView<AuctionLot> lotTable;

    @FXML
    private TableColumn<AuctionLot, String> lotIdColumn;

    @FXML
    private TableColumn<AuctionLot, String> titleColumn;

    @FXML
    private TableColumn<AuctionLot, String> typeColumn;

    @FXML
    private TableColumn<AuctionLot, String> yearColumn;

    @FXML
    private TableColumn<AuctionLot, String> priceColumn;

    @FXML
    private TableColumn<AuctionLot, String> statusColumn;

    @FXML
    private void initialize() {
        typeComboBox.getItems().addAll(ANY_TYPE, "Ceramics", "Furniture", "Art", "Jewellery", "Collectables", "Other");
        typeComboBox.setValue(ANY_TYPE);

        sortComboBox.getItems().addAll(SORT_OPTIONS);
        sortComboBox.setValue(SORT_OPTIONS[0]);

        lotIdColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLotId()));
        titleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));
        typeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));
        yearColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getYear())));
        priceColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%.2f", cell.getValue().getPrice())));
        statusColumn.setCellValueFactory(cell -> {
            AuctionLot lot = cell.getValue();
            if (lot.isSold()) {
                return new SimpleStringProperty(String.format("Sold €%.2f", lot.getFinalPrice()));
            }
            return new SimpleStringProperty("Available");
        });

        // The order of the results comes from our own Sorter class,
        // so stop JavaFX from re-sorting the table when a header is clicked
        lotIdColumn.setSortable(false);
        titleColumn.setSortable(false);
        typeColumn.setSortable(false);
        yearColumn.setSortable(false);
        priceColumn.setSortable(false);
        statusColumn.setSortable(false);

        lotTable.setPlaceholder(new Label("No auction lots match your search"));

        // Show every lot when the page first opens
        search();
    }

    // Filters lots by any of name, type, year and keyword (sold and unsold), then sorts them
    @FXML
    public void search() {
        String name = nameField.getText().trim().toLowerCase();
        String type = typeComboBox.getValue();
        String yearText = yearField.getText().trim();
        String keyword = keywordField.getText().trim().toLowerCase();

        // Year is optional, but if entered it must be a whole number
        boolean filterByYear = !yearText.isEmpty();
        int year = 0;
        if (filterByYear) {
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException e) {
                feedbackLabel.setText("Year must be a whole number, e.g. 1880");
                return;
            }
        }

        // If a type is chosen, use the lotsByType hash table to jump straight to
        // the lots of that type instead of checking every lot in the system
        CustomLinkedList<AuctionLot> candidates;
        if (type == null || type.equals(ANY_TYPE)) {
            candidates = App.auctionSystem.getAllLots();
        } else {
            candidates = App.auctionSystem.getLotsByType(type);
        }

        // Keep only the lots that match every filled-in field
        CustomLinkedList<AuctionLot> matches = new CustomLinkedList<>();
        for (AuctionLot lot : candidates) {
            if (!name.isEmpty() && !lot.getTitle().toLowerCase().contains(name)) {
                continue;
            }
            if (filterByYear && lot.getYear() != year) {
                continue;
            }
            if (!keyword.isEmpty() && !lot.getDescription().toLowerCase().contains(keyword)) {
                continue;
            }
            matches.add(lot);
        }

        CustomLinkedList<AuctionLot> sorted = applySort(matches);

        lotTable.getItems().clear();
        for (AuctionLot lot : sorted) {
            lotTable.getItems().add(lot);
        }
        feedbackLabel.setText(sorted.size() + " lot(s) found");
    }

    // Turns the chosen sort option into a call to Sorter.sortLots
    private CustomLinkedList<AuctionLot> applySort(CustomLinkedList<AuctionLot> lots) {
        int option = sortComboBox.getSelectionModel().getSelectedIndex();
        switch (option) {
            case 1:
                return Sorter.sortLots(lots, "title", false);
            case 2:
                return Sorter.sortLots(lots, "year", true);
            case 3:
                return Sorter.sortLots(lots, "year", false);
            case 4:
                return Sorter.sortLots(lots, "type", true);
            case 5:
                return Sorter.sortLots(lots, "price", true);
            case 6:
                return Sorter.sortLots(lots, "price", false);
            default:
                return Sorter.sortLots(lots, "title", true);
        }
    }

    @FXML
    private void backToMain() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("homePage.fxml")
            );

            Scene scene = new Scene(root);

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
