package com.sveta.javafx.controllers;

import com.sveta.javafx.table.TrainRunView;
import com.sveta.javafx.ticket.TicketDialogController;
import com.sveta.route.TrainRun;
import com.sveta.tickets.Ticket;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

public class InfoController {

    @FXML
    private Label selectedTrainLabel;
    @FXML
    private Label carriagesLabel;
    @FXML
    private Label freeSeatsLabel;
    @FXML
    private Label departureLabel;

    @FXML
    private Label directionLabel;
    @FXML
    private Label stationsLabel;
    @FXML
    private Label compositionLabel;
    @FXML
    private Label capacityLabel;
    @FXML
    private Label soldLabel;
    @FXML
    private Label specialLabel;
    @FXML
    private Label locomotiveLabel;
    @FXML
    private Button buyTicketButton;

    private ObservableValue<TrainRun> selected;
    private Consumer<Ticket> onPurchased;

    public record InfoWindow(Stage stage, InfoController controller) {}

    public static InfoWindow open(
            Window owner,
            ObservableValue<TrainRun> selected,
            Consumer<Ticket> onPurchased
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    InfoController.class.getResource("/com.sveta.javafx/info.fxml"));
            Parent content = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Train info");
            stage.initOwner(owner);
            stage.setScene(new Scene(content));

            stage.setMinWidth(380);
            stage.setMinHeight(420);
            stage.sizeToScene();

            InfoController controller = loader.getController();
            controller.bind(selected, onPurchased);
            return new InfoWindow(stage, controller);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @FXML
    private void onBuyTicketAction() {
        TrainRun run = selected.getValue();
        if (run == null) return;
        Stage owner = (Stage) buyTicketButton.getScene().getWindow();
        TicketDialogController.open(owner, run, onPurchased);
    }

    private void bind(
            ObservableValue<TrainRun> selected,
            Consumer<Ticket> onPurchased) {
        this.selected = selected;
        this.onPurchased = onPurchased;
        selected.addListener((obs, oldRun, newRun) -> refresh());
        refresh();
    }

    public void refresh() {
        TrainRun run = selected.getValue();
        selectedTrainLabel.setText(TrainRunView.selectedText(run));
        buyTicketButton.setDisable(run == null);

        if (run == null) {
            carriagesLabel.setText("—");
            freeSeatsLabel.setText("—");
            departureLabel.setText("—");
            directionLabel.setText("—");
            stationsLabel.setText("—");
            compositionLabel.setText("—");
            capacityLabel.setText("—");
            soldLabel.setText("—");
            specialLabel.setText("—");
            locomotiveLabel.setText("—");
            return;
        }

        carriagesLabel.setText(String.valueOf(run.getTrain().getCarriageCount()));
        freeSeatsLabel.setText(String.valueOf(TrainRunView.freeSeats(run)));
        departureLabel.setText(TrainRunView.departure(run));

        directionLabel.setText(TrainRunView.direction(run));
        stationsLabel.setText(TrainRunView.stations(run));
        compositionLabel.setText(TrainRunView.composition(run));
        capacityLabel.setText(String.valueOf(TrainRunView.capacity(run)));
        soldLabel.setText(String.valueOf(TrainRunView.soldTickets(run)));
        specialLabel.setText(String.valueOf(TrainRunView.specialSeats(run)));
        locomotiveLabel.setText(TrainRunView.locomotive(run));
    }
}