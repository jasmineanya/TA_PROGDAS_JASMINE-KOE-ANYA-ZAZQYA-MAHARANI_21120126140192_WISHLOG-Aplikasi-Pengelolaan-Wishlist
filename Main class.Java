package org.example;

import javafx.application.Application; //MEMANGGIL CLASS APP
import javafx.scene.Scene; // GUI
import javafx.stage.Stage; //JENDELA UTAMA APP

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        MainUI ui = new MainUI();
        stage.setTitle("WishLog - Wishlist & Goal Tracker");
        stage.setScene(new Scene(ui.createLayout(stage), 1250, 800));
        stage.setMinWidth(1050);
        stage.setMinHeight(700);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args); // perintah untuk menjalankan aplikasi JavaFX
    }
}
