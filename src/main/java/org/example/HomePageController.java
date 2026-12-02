package org.example;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import java.io.IOException;

public class HomePageController {
    @FXML
    private BorderPane mainPane;

    // Load a new page into the centre of the main window
    private void loadPage(String filename) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(filename));

            mainPane.setCenter(page);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Open add auction lot screen
    @FXML
    private void openAddAuctionLot(){
        loadPage("addAuctionLot.fxml");
    }

    //Open search lot screen and so on...
    @FXML
    private void openSearchAuctionLot(){
        loadPage("searchLot.fxml");
    }

    @FXML
    private void openViewAuctionLot(){
        loadPage("auctionLotDetails.fxml");
    }

    @FXML
    private void openAddBidder(){
        loadPage("addBidder.fxml");
    }

    @FXML
    private void openSearchBidder(){
        loadPage("searchBidder.fxml");
    }

    @FXML
    private void openViewBidders(){
        loadPage("bidderDetails.fxml");
    }

    @FXML
    private void openMakeABid(){
        loadPage("addBid.fxml");
    }

    @FXML
    private void openLotDetails(){
        loadPage("auctionLotDetails.fxml");
    }

    // Platform.exit() (not System.exit) so App.stop() runs and the data is auto-saved
    @FXML
    private void exit(){
        Platform.exit();
    }

    // Save everything to the XML file
    @FXML
    private void save(){
        if (App.saveData()) {
            showMessage(Alert.AlertType.INFORMATION, "Data saved to " + App.SAVE_FILE);
        } else {
            showMessage(Alert.AlertType.ERROR, "Could not save to " + App.SAVE_FILE);
        }
    }

    // Reload everything from the XML file, replacing the current data
    @FXML
    private void load(){
        if (App.loadData()) {
            mainPane.setCenter(null); // clear any open page so it doesn't show old data
            showMessage(Alert.AlertType.INFORMATION, "Data loaded from " + App.SAVE_FILE);
        } else {
            showMessage(Alert.AlertType.ERROR, "Could not load " + App.SAVE_FILE);
        }
    }

    private void showMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
