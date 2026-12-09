package cl.duoc.bitacora;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Bitácora de la Memoria");
        stage.setScene(new Scene(new StackPane(new Label("Bitácora de la Memoria")), 640, 400));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
