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

public class SearchLotController {

    @FXML
    private Button backButton;

    @FXML
    private TextField titleField;

    @FXML
    private ComboBox<String> typeComboBox;

    @FXML
    private TextField yearField;

    @FXML
    private TextField keywordField;

    @FXML
    private ComboBox<String> sortComboBox;

    @FXML
    private TableView<AuctionLot> lotTable;

    @FXML
    private TableColumn<AuctionLot, String> lotIdColumn;

    @FXML
    private TableColumn<AuctionLot, String> lotTitleColumn;

    @FXML
    private TableColumn<AuctionLot, String> typeColumn;

    @FXML
    private TableColumn<AuctionLot, Integer> yearColumn;

    @FXML
    private TableColumn<AuctionLot, Double> priceColumn;

    @FXML
    private TableColumn<AuctionLot, String> statusColumn;

    //put information inside combo boxes
    @FXML
    private void initialize() {
        typeComboBox.getItems().addAll("All", "Ceramics", "Furniture", "Art", "Jewellery", "Collectables", "Other");
        typeComboBox.setValue("All");

        //putting sorting options
        sortComboBox.getItems().addAll("Title A-Z", "Title Z-A", "Year Ascending", "Year Descending", "Type A-Z", "Type Z-A", "Price Ascending", "Price Descending", "Availability Ascending", "Available");
        sortComboBox.setValue("Title A-Z");

        //put info inside the table columns
        lotIdColumn.setCellValueFactory(new PropertyValueFactory<>("lotId"));
        lotTitleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        //display status of each lot
        statusColumn.setCellValueFactory(cellData -> {
            AuctionLot lot = cellData.getValue();
            if (lot.isSold()) {
                return new SimpleStringProperty("Sold");
            } else {
                return new SimpleStringProperty("Available");
            }
        });

        //disable javafx built-in sorting options
        lotIdColumn.setSortable(false);
        lotTitleColumn.setSortable(false);
        typeColumn.setSortable(false);
        yearColumn.setSortable(false);
        priceColumn.setSortable(false);
        statusColumn.setSortable(false);

        //display all lots when page opens
        search();

        //auto search
        titleField.textProperty().addListener((observable, oldValue, newValue) -> search());
        yearField.textProperty().addListener((observable, oldValue, newValue) -> search());
        keywordField.textProperty().addListener((observable, oldValue, newValue) -> search());
        typeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> search());
        sortComboBox.valueProperty().addListener((observable, oldValue, newValue) -> search());
    }

    @FXML
    private void search() {
        //get the search criteria
        String title = titleField.getText().trim().toLowerCase();
        String type = typeComboBox.getValue();
        String year = yearField.getText().trim();
        String keyword = keywordField.getText().trim().toLowerCase();

        //check if year entered is valid using regular expressions
        if(!year.isEmpty() && !year.matches("[0-9]{1,4}")){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please enter a valid year");
            alert.showAndWait();
            return;
        }

        //get the lots using hashing if a type is selected
        CustomLinkedList<AuctionLot> lots;
        if(type == null || type.equals("All")){
            lots = App.auctionSystem.getAllLots();
        } else{
            lots = App.auctionSystem.getLotsByType(type);
        }

        //store matching lots
        CustomLinkedList<AuctionLot> results = new CustomLinkedList<>();
        for(AuctionLot lot : lots){
            boolean matchesTitle = title.isEmpty() || lot.getTitle().toLowerCase().contains(title);
            boolean matchesYear = year.isEmpty() || lot.getYear() == Integer.parseInt(year);
            boolean matchesKeyword = keyword.isEmpty() || lot.getDescription().toLowerCase().contains(keyword);

            //add lots that match the search criteria
            if(matchesTitle && matchesYear && matchesKeyword){
                results.add(lot);
            }
        }


        //sort the matching lots
        String sortOption = sortComboBox.getValue();

        if("Title A-Z".equals(sortOption)){
            results = Sorter.sortLots(results, "title", true);
        }
        else if("Title Z-A".equals(sortOption)){
            results = Sorter.sortLots(results, "title", false);
        }
        else if("Year Ascending".equals(sortOption)){
            results = Sorter.sortLots(results, "year", true);
        }
        else if("Year Descending".equals(sortOption)){
            results = Sorter.sortLots(results, "year", false);
        }
        else if("Type A-Z".equals(sortOption)){
            results = Sorter.sortLots(results, "type", true);
        }
        else if("Type Z-A".equals(sortOption)){
            results = Sorter.sortLots(results, "type", false);
        }
        else if("Price Ascending".equals(sortOption)){
            results = Sorter.sortLots(results, "price", true);
        }
        else if("Price Descending".equals(sortOption)){
            results = Sorter.sortLots(results, "price", false);
        }
        else if("Available".equals(sortOption)){
            results = Sorter.sortLots(results, "available", true);
        }


        //display the sorted search results
        lotTable.getItems().clear();
        for(AuctionLot lot : results){
            lotTable.getItems().add(lot);
        }
    }

    @FXML
    private void clear(){
        titleField.clear();
        yearField.clear();
        keywordField.clear();
        typeComboBox.setValue("All");
        sortComboBox.setValue("Title A-Z");

        search();
    }

    @FXML
    private void viewLotDetails(MouseEvent event){
        if(event.getClickCount() == 2){
            AuctionLot lot = lotTable.getSelectionModel().getSelectedItem();
            if(lot == null){
                return;
            }

            try{
                FXMLLoader loader = new FXMLLoader(getClass().getResource("auctionLotDetails.fxml"));
                Parent page  = loader.load();
                // get the auction lot details controller
                AuctionLotDetailsController controller = loader.getController();

                //select the auction lot
                controller.selectLotById(lot.getLotId());

                //display the page in the main pane
                BorderPane mainPane = (BorderPane) lotTable.getScene().getRoot();
                mainPane.setCenter(page);
            } catch (IOException e) {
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
