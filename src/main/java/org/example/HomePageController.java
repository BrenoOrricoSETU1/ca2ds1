package org.example;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import java.io.IOException;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import java.util.Random;

public class HomePageController {
    @FXML
    private BorderPane mainPane;

    //1st box
    @FXML
    private VBox lotBox1;
    @FXML private ImageView lotImageView1;
    @FXML private Label titleLabel1;
    @FXML private Label typeLabel1;
    @FXML private Label currentBidLabel1;
    @FXML private Label priceLabel1;

    //2nd box
    @FXML
    private VBox lotBox2;
    @FXML private ImageView lotImageView2;
    @FXML private Label titleLabel2;
    @FXML private Label typeLabel2;
    @FXML private Label currentBidLabel2;
    @FXML private Label priceLabel2;

    //3rd box
    @FXML
    private VBox lotBox3;
    @FXML private ImageView lotImageView3;
    @FXML private Label titleLabel3;
    @FXML private Label typeLabel3;
    @FXML private Label currentBidLabel3;
    @FXML private Label priceLabel3;

    private AuctionLot randomLot1;
    private AuctionLot randomLot2;
    private AuctionLot randomLot3;

    //the home page content, kept so we can go back to it
    private javafx.scene.Node homeContent;

    @FXML
    private void initialize() {
        homeContent = mainPane.getCenter();
        displayRandomLots();
    }

    //show the home page again with fresh lots (used after loading data)
    private void goHome() {
        displayRandomLots();
        mainPane.setCenter(homeContent);
    }

    //select three unsold lots
    private void displayRandomLots() {
        CustomLinkedList<AuctionLot> availableLots = new CustomLinkedList<>();

        //get all avaiable lots
        for(AuctionLot lot : App.auctionSystem.getAllLots()){
            if(!lot.isSold()){
                availableLots.add(lot);
            }
        }
        randomLot1 = selectRandomLot(availableLots);
        randomLot2 = selectRandomLot(availableLots);
        randomLot3 = selectRandomLot(availableLots);

        //display lots
        displayLot(randomLot1, lotBox1, lotImageView1, titleLabel1, typeLabel1, currentBidLabel1, priceLabel1);
        displayLot(randomLot2, lotBox2, lotImageView2, titleLabel2, typeLabel2, currentBidLabel2, priceLabel2);
        displayLot(randomLot3, lotBox3, lotImageView3, titleLabel3, typeLabel3, currentBidLabel3, priceLabel3);
    }

    //select rnadom lot from the list
    private AuctionLot selectRandomLot(CustomLinkedList<AuctionLot> avaiableLots) {
        if(avaiableLots.isEmpty()){
            return null;
        }

        Random random = new Random();
        int randomIndex = random.nextInt(avaiableLots.size());
        int index = 0;
        AuctionLot selectedLot = null;

        for(AuctionLot lot : avaiableLots){
            if(index == randomIndex){
                selectedLot = lot;
                break;
            }
            index++;
        }
        //remove the selected lot to avoid duplicates
        avaiableLots.removeAt(randomIndex);
        return selectedLot;
    }

    //display the information of selected aution lot
    private void displayLot(AuctionLot lot, VBox lotBox, ImageView imageView, Label titleLabel, Label typeLabel, Label currentBidLabel, Label priceLabel) {
        //hide the card if lot not avaiable
        if(lot == null){
            lotBox.setVisible(false);
            return;
        }

        lotBox.setVisible(true);
        titleLabel.setText(lot.getTitle());
        typeLabel.setText("Type: " + lot.getType());
        priceLabel.setText("Price: €" + lot.getPrice());

        //display highest bid
        Bid highestBid = lot.getHighestBid();
        if(highestBid == null){
            currentBidLabel.setText("No bids yet");
        } else {
            currentBidLabel.setText("Current bid: €" + highestBid.getAmount());
        }

        //display image of each lot
        imageView.setImage(null);
        if(lot.getImageUrl() != null && !lot.getImageUrl().isEmpty()){
            try{
                if(lot.getImageUrl().startsWith("/images/")){
                    imageView.setImage(new Image(getClass().getResourceAsStream(lot.getImageUrl())));
                } else{
                    imageView.setImage(new Image(lot.getImageUrl()));
                }
            } catch (Exception e){
                System.out.println("Could not load image" + lot.getImageUrl());;
            }
        }
    }

    @FXML
    private void viewLot1(MouseEvent event) {
        if(event.getClickCount() == 2){
            openLotDetails(randomLot1);
        }
    }
    @FXML
    private void viewLot2(MouseEvent event) {
        if(event.getClickCount() == 2){
            openLotDetails(randomLot2);
        }
    }
    @FXML
    private void viewLot3(MouseEvent event) {
        if(event.getClickCount() == 2){
            openLotDetails(randomLot3);
        }
    }

    //open the details of selected lot
    private void openLotDetails(AuctionLot lot) {
        if(lot==null){
            return;
        }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("auctionLotDetails.fxml"));
            Parent page = loader.load();
            AuctionLotDetailsController controller = loader.getController();
            controller.selectLotById(lot.getLotId());
            mainPane.setCenter(page);
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    private void openMakeABid(AuctionLot lot){
        if(lot==null){
            return;
        }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addBid.fxml"));
            Parent page = loader.load();
            AddBidController controller = loader.getController();
            controller.selectLotById(lot.getLotId());
            mainPane.setCenter(page);
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    private void makeBid1(){
        openMakeABid(randomLot1);
    }
    @FXML
    private void makeBid2(){
        openMakeABid(randomLot2);
    }
    @FXML
    private void makeBid3(){
        openMakeABid(randomLot3);
    }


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
            goHome(); // back to the home page, showing the newly loaded lots
            showMessage(Alert.AlertType.INFORMATION, "Data loaded from " + App.SAVE_FILE);
        } else {
            showMessage(Alert.AlertType.ERROR, "Could not load " + App.SAVE_FILE);
        }
    }

    // Replace everything in the system with the example lots, bidders and bids,
    // the same way Load replaces everything with the save file
    @FXML
    private void loadSampleData(){
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("This will replace ALL current data with the sample data. Continue?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        App.auctionSystem.loadSampleData();
        goHome(); // back to the home page, showing the newly loaded lots
        showMessage(Alert.AlertType.INFORMATION, "Sample data loaded: "
                + App.auctionSystem.getNumberOfLots() + " lots, "
                + App.auctionSystem.getNumberOfBidders() + " bidders, "
                + App.auctionSystem.getNumberOfBids() + " bids in the system");
    }

    private void showMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
