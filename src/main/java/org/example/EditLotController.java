package org.example;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class EditLotController {

    @FXML
    private ComboBox<String> selectLotComboBox;

    @FXML
    private TextField titleField;

    @FXML
    private TextField priceField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<String> selectTypeComboBox;

    @FXML
    private TextArea descriptionField;

    @FXML
    private ImageView lotImageView;

    @FXML
    private Label feedbackLabel;

    private String imagePath;

    @FXML
    private void initialize(){
        for(AuctionLot lot : App.auctionSystem.getAllLots()){
            selectLotComboBox.getItems().add(lot.getLotId() + " - " + lot.getTitle());
        }
        selectTypeComboBox.getItems().addAll("Ceramics", "Furniture", "Art", "Jewellery", "Collectables", "Other");
    }

    // Show selected lot details
    @FXML
    private void selectLot(){
        if(selectLotComboBox.getValue() == null){
            return;
        }

        // Get selected lot ID
        String lotId = selectLotComboBox.getValue().split(" - ")[0];

        // Find lot by hash
        AuctionLot lot = App.auctionSystem.getLot(lotId);
        if(lot == null){
            return;
        }

        // Fill fields with lot details
        titleField.setText(lot.getTitle());
        selectTypeComboBox.setValue(lot.getType());
        descriptionField.setText(lot.getDescription());
        priceField.setText(String.valueOf(lot.getPrice()));

        // Convert stored year to date
        datePicker.setValue(LocalDate.of(lot.getYear(),1,1));

        // Show lot image
        imagePath = lot.getImageUrl();
        lotImageView.setImage(null);
        if(imagePath != null && !imagePath.isEmpty()){

            try{
                if(imagePath.startsWith("/images/")){
                    lotImageView.setImage(new Image(getClass().getResourceAsStream(imagePath)));
                } else{
                    lotImageView.setImage(new Image(imagePath));
                }
            } catch (Exception e){
                System.out.println("could not load image: " + imagePath);
            }
            lotImageView.setImage(new Image(imagePath));
        } else{
            lotImageView.setImage(null);
        }
        feedbackLabel.setText("");
    }

    // Change image
    @FXML
    private void chooseImage(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose new image");

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        File file = fileChooser.showOpenDialog(lotImageView.getScene().getWindow());
        if(file != null){
            imagePath = file.toURI().toString();
            lotImageView.setImage(new Image(imagePath));
        }
    }

    // Validate and edit lot
    @FXML
    private void editLot(){
        if(selectLotComboBox.getValue() == null){
            feedbackLabel.setText("Select a lot");
            return;
        }
        String lotId = selectLotComboBox.getValue().split(" - ")[0];
        String title = titleField.getText().trim();
        String type = selectTypeComboBox.getValue();
        LocalDate date = datePicker.getValue();
        String description = descriptionField.getText().trim();

        // Check all fields are filled
        if(title.isEmpty() ||
                type == null ||
                date == null ||
                description.isEmpty() ||
                priceField.getText().isEmpty()){
            feedbackLabel.setText("Please, fill all the fields");
            return;
        }
        try{
            // Convert price to double
            double price = Double.parseDouble(priceField.getText());
            if(price <= 0){
                feedbackLabel.setText("Please, enter a valid price");
                return;
            }

            // Get year from date picker
            int year = date.getYear();

            // Update lot
            if(App.auctionSystem.editLot(lotId, title, description, type, year, price, imagePath)){
                // Items are "LOT1 - Title", so use selected index
                int index = selectLotComboBox.getSelectionModel().getSelectedIndex();
                selectLotComboBox.getItems().set(index, lotId + " - " + title);
                selectLotComboBox.setValue(lotId + " - " + title);
                feedbackLabel.setText("Successfully edited lot");
            } else{
                feedbackLabel.setText("Unable to edit lot");
            }
        } catch(NumberFormatException e){
            feedbackLabel.setText("Please, enter a valid price");
        }
    }

    @FXML
    private Button backButton;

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
