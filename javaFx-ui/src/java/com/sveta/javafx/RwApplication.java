package com.sveta.javafx;

import com.sveta.javafx.controllers.RwController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class RwApplication extends Application {
    private RwController controller;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                RwApplication.class.getResource("/com.sveta.javafx/ui.fxml"));

        Scene scene = new Scene(loader.load(), 1100, 700);
        controller = loader.getController();

        stage.setTitle("RW System — Train Schedule");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.stopClock();
        }
    }
}