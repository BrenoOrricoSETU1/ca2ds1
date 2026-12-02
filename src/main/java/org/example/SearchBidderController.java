package org.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.input.MouseEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;

public class SearchBidderController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField addressField;

    @FXML
    private ComboBox <String> sortComboBox;

    @FXML
    private TableView <Bidder> bidderTable;

    @FXML
    private TableColumn <Bidder, String> bidderIdColumn;

    @FXML
    private TableColumn <Bidder, String> nameColumn;

    @FXML
    private TableColumn <Bidder, String> addressColumn;

    @FXML
    private TableColumn <Bidder, String> phoneColumn;

    @FXML
    private TableColumn <Bidder, String> emailColumn;

    @FXML
    private Button backButton;

    @FXML
    private void initialize() {
        //filling sorting options box
        sortComboBox.getItems().addAll("Name A-Z", "Name Z-A", "Address A-Z", "Address Z-A");

        sortComboBox.setValue("Name A-Z");

        //set up table columns
        bidderIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBidderId()));
        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        addressColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAddress()));
        phoneColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPhone()));
        emailColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));

        //disable JavaFx build-in sorting
        bidderIdColumn.setSortable(false);
        nameColumn.setSortable(false);
        addressColumn.setSortable(false);
        phoneColumn.setSortable(false);
        emailColumn.setSortable(false);

        //displaying all bidders
        search();

        //auto search
        nameField.textProperty().addListener((observable, oldValue, newValue) -> search());
        addressField.textProperty().addListener((observable, oldValue, newValue) -> search());
        sortComboBox.valueProperty().addListener((observable, oldValue, newValue) -> search());
    }

    @FXML
    private void search(){
        //get search criteria
        String name = nameField.getText().trim().toLowerCase();
        String address = addressField.getText().trim().toLowerCase();

        //get all bidders
        CustomLinkedList<Bidder> bidders = App.auctionSystem.getAllBidders();

        //store matching bidders
        CustomLinkedList<Bidder> results = new CustomLinkedList<>();
        for(Bidder bidder : bidders){
            boolean matchesName = name.isEmpty() || bidder.getName().toLowerCase().contains(name);
            boolean matchesAddress = address.isEmpty() || bidder.getAddress().toLowerCase().contains(address);

            //add bidders that matches the criteria
            if(matchesName && matchesAddress){
                results.add(bidder);
            }
        }

        //sort matching bidders
        String sortOption = sortComboBox.getValue();
        if("Name A-Z".equals(sortOption)){
            results = Sorter.sortBidders(results, "name", true);
        }
        else if("Name Z-A".equals(sortOption)){
            results = Sorter.sortBidders(results, "name", false);
        }
        else if("Address A-Z".equals(sortOption)){
            results = Sorter.sortBidders(results, "address", true);
        }
        else if("Address Z-A".equals(sortOption)){
            results = Sorter.sortBidders(results, "address", false);
        }
        //display sorted search results
        bidderTable.getItems().clear();
        for(Bidder bidder : results){
            bidderTable.getItems().add(bidder);
        }
    }

    @FXML
    private void viewBidderDetails(MouseEvent event){
        if (event.getClickCount() == 2) {
            Bidder bidder = bidderTable.getSelectionModel().getSelectedItem();
            if(bidder == null){
                return;
            }

            try{
                FXMLLoader loader = new FXMLLoader(getClass().getResource("bidderDetails.fxml"));
                Parent page = loader.load();
                BidderDetailsController controller = loader.getController();
                controller.selectBidderById(bidder.getBidderId());

                BorderPane mainPane = (BorderPane) bidderTable.getScene().getRoot();
                mainPane.setCenter(page);
            } catch(IOException e){
                e.printStackTrace();
            }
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
