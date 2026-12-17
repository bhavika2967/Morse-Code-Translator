package com.morsecode.translator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Application entry point for the Morse Code Translator JavaFX desktop application.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            Objects.requireNonNull(
                getClass().getResource("/com/morsecode/translator/main-view.fxml"),
                "Could not locate main-view.fxml"
            )
        );

        Parent root = loader.load();
        Scene scene = new Scene(root, 1020, 720);
        scene.getStylesheets().add(
            Objects.requireNonNull(
                getClass().getResource("/com/morsecode/translator/styles.css"),
                "Could not locate styles.css"
            ).toExternalForm()
        );

        primaryStage.setTitle("Morse Code Translator");
        primaryStage.setMinWidth(840);
        primaryStage.setMinHeight(640);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
