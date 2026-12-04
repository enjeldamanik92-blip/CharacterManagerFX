package com.unpri.charactermanager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Titik masuk Character Manager v0.7 (versi uji: hanya jendela kosong). */
public class CharacterManagerApp extends Application {

    @Override
    public void start(Stage stage) {
        Label hello = new Label("JavaFX menyala!");
        Scene scene = new Scene(new StackPane(hello), 480, 320);
        stage.setTitle("Character Manager v0.7");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
