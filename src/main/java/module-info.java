module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires xstream;

    // javafx.fxml needs reflection for controllers, xstream needs it to save/load the data classes
    opens org.example to javafx.fxml, xstream;
    exports org.example;
}
