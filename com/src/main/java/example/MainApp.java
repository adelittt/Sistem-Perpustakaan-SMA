package example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Ini akan memanggil file FXML, bukan kode lama!
        Parent root = FXMLLoader.load(getClass().getResource("/example/MainView.fxml"));
        stage.setScene(new Scene(root));
        stage.setTitle("Aplikasi Tabungin");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}