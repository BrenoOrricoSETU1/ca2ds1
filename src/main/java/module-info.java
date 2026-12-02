module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires xstream;

    opens org.example to javafx.fxml, xstream;
    exports org.example;
}