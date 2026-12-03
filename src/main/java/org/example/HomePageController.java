package org.example;

import java.io.IOException;
import java.util.Random;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class HomePageController {
    @FXML
    private BorderPane mainPane;

    // 1st box
    @FXML
    private VBox lotBox1;
    @FXML private ImageView lotImageView1;
    @FXML private Label titleLabel1;
    @FXML private Label typeLabel1;
    @FXML private Label currentBidLabel1;
    @FXML private Label priceLabel1;

    // 2nd box
    @FXML
    private VBox lotBox2;
    @FXML private ImageView lotImageView2;
    @FXML private Label titleLabel2;
    @FXML private Label typeLabel2;
    @FXML private Label currentBidLabel2;
    @FXML private Label priceLabel2;

    // 3rd box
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

    // Home page content, kept for going back
    private javafx.scene.Node homeContent;

    @FXML
    private void initialize() {
        homeContent = mainPane.getCenter();
        displayRandomLots();
    }

    // Show home page with new things
    private void goHome() {
        displayRandomLots();
        mainPane.setCenter(homeContent);
    }

    // Pick three unsold lots
    private void displayRandomLots() {
        CustomLinkedList<AuctionLot> availableLots = new CustomLinkedList<>();

        // Get available lots
        for(AuctionLot lot : App.auctionSystem.getAllLots()){
            if(!lot.isSold()){
                availableLots.add(lot);
            }
        }
        randomLot1 = selectRandomLot(availableLots);
        randomLot2 = selectRandomLot(availableLots);
        randomLot3 = selectRandomLot(availableLots);

        // Show lots
        displayLot(randomLot1, lotBox1, lotImageView1, titleLabel1, typeLabel1, currentBidLabel1, priceLabel1);
        displayLot(randomLot2, lotBox2, lotImageView2, titleLabel2, typeLabel2, currentBidLabel2, priceLabel2);
        displayLot(randomLot3, lotBox3, lotImageView3, titleLabel3, typeLabel3, currentBidLabel3, priceLabel3);
    }

    // Pick random lot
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
        // Remove picked lot to avoid duplicates
        avaiableLots.removeAt(randomIndex);
        return selectedLot;
    }

    // Show lot info
    private void displayLot(AuctionLot lot, VBox lotBox, ImageView imageView, Label titleLabel, Label typeLabel, Label currentBidLabel, Label priceLabel) {
        // Hide card if no lot
        if(lot == null){
            lotBox.setVisible(false);
            return;
        }

        lotBox.setVisible(true);
        titleLabel.setText(lot.getTitle());
        typeLabel.setText("Type: " + lot.getType());
        priceLabel.setText("Price: €" + lot.getPrice());

        // Show highest bid
        Bid highestBid = lot.getHighestBid();
        if(highestBid == null){
            currentBidLabel.setText("No bids yet");
        } else {
            currentBidLabel.setText("Current bid: €" + highestBid.getAmount());
        }

        // Show lot image
        setFixedImage(imageView, null);
        if(lot.getImageUrl() != null && !lot.getImageUrl().isEmpty()){
            try{
                if(lot.getImageUrl().startsWith("/images/")){
                    setFixedImage(imageView, new Image(getClass().getResourceAsStream(lot.getImageUrl())));
                } else{
                    setFixedImage(imageView, new Image(lot.getImageUrl()));
                }
            } catch (Exception e){
                System.out.println("Could not load image" + lot.getImageUrl());
            }
        }
    }

    // Centre-crop image to fill the fixed fitWidth x fitHeight box
    private void setFixedImage(ImageView imageView, Image image) {
        imageView.setImage(image);
        imageView.setViewport(null);
        if(image == null || image.getWidth() == 0 || image.getHeight() == 0){
            return;
        }

        double boxRatio = imageView.getFitWidth() / imageView.getFitHeight();
        double w = image.getWidth();
        double h = image.getHeight();

        if(w / h > boxRatio){
            // Too wide, trim the sides
            double cropW = h * boxRatio;
            imageView.setViewport(new Rectangle2D((w - cropW) / 2, 0, cropW, h));
        } else {
            // Too tall, trim top and bottom
            double cropH = w / boxRatio;
            imageView.setViewport(new Rectangle2D(0, (h - cropH) / 2, w, cropH));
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

    // Open lot details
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


    // Load page into main window centre
    private void loadPage(String filename) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(filename));

            mainPane.setCenter(page);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Open add lot screen
    @FXML
    private void openAddAuctionLot(){
        loadPage("addAuctionLot.fxml");
    }

    // Open search lot screen, etc.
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

    // Platform.exit() so App.stop() auto-saves
    @FXML
    private void exit(){
        Platform.exit();
    }

    // Save to XML
    @FXML
    private void save(){
        if (App.saveData()) {
            showMessage(Alert.AlertType.INFORMATION, "Data saved to " + App.SAVE_FILE);
        } else {
            showMessage(Alert.AlertType.ERROR, "Could not save to " + App.SAVE_FILE);
        }
    }

    // Reload from XML
    @FXML
    private void load(){
        if (App.loadData()) {
            goHome(); // back to home page
            showMessage(Alert.AlertType.INFORMATION, "Data loaded from " + App.SAVE_FILE);
        } else {
            showMessage(Alert.AlertType.ERROR, "Could not load " + App.SAVE_FILE);
        }
    }

    // Replace all data with sample data
    @FXML
    private void loadSampleData(){
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("This will replace ALL current data with the sample data. Continue?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        App.auctionSystem.loadSampleData();
        goHome(); // back to home page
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
