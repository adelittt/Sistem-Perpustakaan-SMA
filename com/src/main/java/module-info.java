module com {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens example to javafx.fxml;
    exports example;
    exports punyaKarin;
    exports punyaKarin.app;
    exports punyaKarin.model;
    exports punyaKarin.db;
}