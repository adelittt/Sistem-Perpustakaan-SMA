module com {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql; // Jika kamu pakai PostgreSQL nantinya

    opens example to javafx.fxml;
    exports example;
}