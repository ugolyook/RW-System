package com.sveta.javafx.controllers;

import com.sveta.javafx.table.TrainRunView;
import com.sveta.route.TrainRun;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;

public class InfoController {

    @FXML
    private Label selectedTrainLabel;
    @FXML
    private Label carriagesLabel;
    @FXML
    private Label freeSeatsLabel;
    @FXML
    private Label departureLabel;

    private ObservableValue<TrainRun> selected;

    public static Stage open(Window owner,
                             ObservableValue<TrainRun> selected) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    InfoController.class.getResource("/com.sveta.javafx/info.fxml"));
            Parent content = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Train info");
            stage.initOwner(owner);
            stage.setScene(new Scene(content, 340, 520));

            loader.<InfoController>getController().bind(selected);
            return stage;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void bind(
            ObservableValue<TrainRun> selected) {
        this.selected = selected;
        selected.addListener((obs, oldRun, newRun) -> refresh());
        refresh();
    }

    public void refresh() {
        TrainRun run = selected.getValue();
        selectedTrainLabel.setText(TrainRunView.selectedText(run));

        if (run == null) {
            carriagesLabel.setText("—");
            freeSeatsLabel.setText("—");
            departureLabel.setText("—");
            return;
        }

        carriagesLabel.setText(String.valueOf(run.getTrain().getCarriageCount()));
        freeSeatsLabel.setText(String.valueOf(TrainRunView.freeSeats(run)));
        departureLabel.setText(TrainRunView.departure(run));
    }
}