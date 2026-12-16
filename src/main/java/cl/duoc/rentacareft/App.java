package cl.duoc.rentacareft;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1060, 670);
        stage.setTitle("Rent-A-Car Rápido y Seguro — Gestión de Flota");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}