package org.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class SearchBidderController {

    // Sort options. The index of each option is used in applySort()
    private static final String[] SORT_OPTIONS = {
            "Name (A-Z)",
            "Name (Z-A)",
            "Address (A-Z)",
            "Address (Z-A)"
    };

    @FXML
    private Button backButton;

    @FXML
    private TextField nameField;

    @FXML
    private TextField addressField;

    @FXML
    private ComboBox<String> sortComboBox;

    @FXML
    private Label feedbackLabel;

    @FXML
    private TableView<Bidder> bidderTable;

    @FXML
    private TableColumn<Bidder, String> bidderIdColumn;

    @FXML
    private TableColumn<Bidder, String> nameColumn;

    @FXML
    private TableColumn<Bidder, String> addressColumn;

    @FXML
    private TableColumn<Bidder, String> phoneColumn;

    @FXML
    private TableColumn<Bidder, String> emailColumn;

    @FXML
    private void initialize() {
        sortComboBox.getItems().addAll(SORT_OPTIONS);
        sortComboBox.setValue(SORT_OPTIONS[0]);

        bidderIdColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBidderId()));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        addressColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAddress()));
        phoneColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPhone()));
        emailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));

        // The order of the results comes from our own Sorter class,
        // so stop JavaFX from re-sorting the table when a header is clicked
        bidderIdColumn.setSortable(false);
        nameColumn.setSortable(false);
        addressColumn.setSortable(false);
        phoneColumn.setSortable(false);
        emailColumn.setSortable(false);

        bidderTable.setPlaceholder(new Label("No bidders match your search"));

        // Show every bidder when the page first opens
        search();
    }

    // Filters bidders by (partial) name and/or address, then sorts them
    @FXML
    public void search() {
        String name = nameField.getText().trim().toLowerCase();
        String address = addressField.getText().trim().toLowerCase();

        // Keep only the bidders that match every filled-in field
        CustomLinkedList<Bidder> matches = new CustomLinkedList<>();
        for (Bidder bidder : App.auctionSystem.getAllBidders()) {
            if (!name.isEmpty() && !bidder.getName().toLowerCase().contains(name)) {
                continue;
            }
            if (!address.isEmpty() && !bidder.getAddress().toLowerCase().contains(address)) {
                continue;
            }
            matches.add(bidder);
        }

        CustomLinkedList<Bidder> sorted = applySort(matches);

        bidderTable.getItems().clear();
        for (Bidder bidder : sorted) {
            bidderTable.getItems().add(bidder);
        }
        feedbackLabel.setText(sorted.size() + " bidder(s) found");
    }

    // Turns the chosen sort option into a call to Sorter.sortBidders
    private CustomLinkedList<Bidder> applySort(CustomLinkedList<Bidder> bidders) {
        int option = sortComboBox.getSelectionModel().getSelectedIndex();
        switch (option) {
            case 1:
                return Sorter.sortBidders(bidders, "name", false);
            case 2:
                return Sorter.sortBidders(bidders, "address", true);
            case 3:
                return Sorter.sortBidders(bidders, "address", false);
            default:
                return Sorter.sortBidders(bidders, "name", true);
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
