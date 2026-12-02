package org.example;

import java.io.File;
import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    // The single save file
    public static final String SAVE_FILE = "auctionData.xml";

    public static AuctionSystem auctionSystem = new AuctionSystem();
    public static Stage stage;

    @Override
    public void start(Stage primaryStage) throws IOException {
        loadData();

        FXMLLoader fxmlLoader =
                new FXMLLoader(App.class.getResource("homePage.fxml"));

        Scene scene = new Scene(fxmlLoader.load());

        stage = primaryStage;
        stage.setScene(scene);
        stage.setTitle("Auction Management System");
        stage.show();
    }

    // Called by JavaFX when the window closes - save everything automatically
    @Override
    public void stop() {
        saveData();
    }

    // Loads the save file if it exists, otherwise starts with an empty system
    public static boolean loadData() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            return false;
        }
        try {
            auctionSystem.load(file);
            return true;
        } catch (Exception e) {
            System.out.println("Could not load " + SAVE_FILE + ": " + e.getMessage());
            return false;
        }
    }

    // Saves all data to the save file
    public static boolean saveData() {
        try {
            auctionSystem.save(new File(SAVE_FILE));
            return true;
        } catch (Exception e) {
            System.out.println("Could not save " + SAVE_FILE + ": " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
