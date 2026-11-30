package com.sveta.javafx.controllers;

import com.sveta.javafx.ScheduleStorageFacade;
import com.sveta.javafx.table.TrainRunFilter;
import com.sveta.javafx.table.TrainRunView;
import com.sveta.javafx.table.TrainTableAdapter;
import com.sveta.javafx.ticket.TicketsController;
import com.sveta.route.Directions;
import com.sveta.route.TrainRun;
import com.sveta.tickets.Ticket;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import com.sveta.serialization.CoreEntitySerializationException;
import com.sveta.serialization.CoreState;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class RwController {
    @FXML
    private BorderPane root;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> typeComboBox;
    @FXML
    private ComboBox<String> directionComboBox;
    @FXML
    private DatePicker departureDatePicker;
    @FXML
    private CheckBox specialSeatsCheckBox;

    private InfoController.InfoWindow infoWindow;
    private TicketsController.TicketsWindow ticketsWindow;
    private TrainTableAdapter tableAdapter;
    private final ScheduleStorageFacade storage = new ScheduleStorageFacade();

    @FXML
    private TableView<TrainRun> trainTable;
    @FXML
    private Label clockLabel;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    @FXML
    private TableColumn<TrainRun, Integer> numberColumn;
    @FXML
    private TableColumn<TrainRun, String> routeColumn;
    @FXML
    private TableColumn<TrainRun, String> typeColumn;
    @FXML
    private TableColumn<TrainRun, String> departureColumn;
    @FXML
    private TableColumn<TrainRun, Integer> freeSeatsColumn;

    private final ObservableList<TrainRun> allRuns =
            FXCollections.observableArrayList();

    private final FilteredList<TrainRun> filteredRuns =
            new FilteredList<>(allRuns, run -> true);

    @FXML
    private void initialize() {
        startClock();
        configureCombos();
        configureTable();
        loadFromStorage();
    }

    private void openInfoWindow() {
        if (infoWindow == null) {
            infoWindow = InfoController.open(
                    root.getScene().getWindow(),
                    tableAdapter.selectedProperty(),
                    this::onTicketPurchased);
        }
        infoWindow.stage().show();
        infoWindow.stage().toFront();
    }

    private void onTicketPurchased(Ticket ticket) {
        try {
            storage.save(new ArrayList<>(allRuns));
        } catch (CoreEntitySerializationException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Ticket was given, but troubles with save: " + e.getMessage()).showAndWait();
        }
        trainTable.refresh();
        if (infoWindow != null) infoWindow.controller().refresh();
        if (ticketsWindow != null) ticketsWindow.controller().refresh();
    }

    @FXML
    private void onButtonTicketsAction() {
        if (ticketsWindow == null) {
            ticketsWindow = TicketsController.open(
                    root.getScene().getWindow(),
                    allRuns,
                    this::onTicketDeleteRequested);
        }
        ticketsWindow.controller().refresh();
        ticketsWindow.stage().show();
        ticketsWindow.stage().toFront();
    }

    private void onTicketDeleteRequested(Ticket ticket) {
        TrainRun run = ticket.trainRun();
        if (run == null || !run.removeTicket(ticket)) {
            return;
        }

        try {
            storage.save(new ArrayList<>(allRuns));
        } catch (CoreEntitySerializationException e) {
            run.addTicket(ticket);
            new Alert(Alert.AlertType.ERROR,
                    "Ticket was deleted, but troubles with save: " + e.getMessage()).showAndWait();
        }

        trainTable.refresh();
        if (infoWindow != null) infoWindow.controller().refresh();
    }

    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            String currentTime = LocalDateTime.now().format(formatter);
            clockLabel.setText(currentTime);
        }));

        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private void configureCombos() {
        typeComboBox.getItems().setAll(
                TrainRunFilter.ALL_TYPES,
                TrainRunView.PASSENGER,
                TrainRunView.EXPRESS);
        directionComboBox.getItems().setAll(
                TrainRunFilter.ALL_DIRECTIONS,
                Directions.FORWARD.name(),
                Directions.BACKWARD.name()
        );

        typeComboBox.getSelectionModel().selectFirst();
        directionComboBox.getSelectionModel().selectFirst();
    }

    private void configureTable() {
        addAdapter();
        tableAdapter.setItems(filteredRuns);
        tableAdapter.onRowDoubleClick(run -> openInfoWindow());
    }

    private void addAdapter() {
        tableAdapter = new TrainTableAdapter(
                trainTable, numberColumn, routeColumn,
                typeColumn, departureColumn, freeSeatsColumn);
    }

    private void loadFromStorage() {
        try {
            CoreState state = storage.load();
            allRuns.setAll(state.trainRuns());
        } catch (CoreEntitySerializationException e) {
            allRuns.clear();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error load");
            alert.setHeaderText("Can't read schedule");
            alert.showAndWait();
        }
    }

    @FXML
    private void onButtonUpdateAction() {
        loadFromStorage();
        filteredRuns.setPredicate(currentFilter());
        if (ticketsWindow != null) ticketsWindow.controller().refresh();
    }

    @FXML
    private void onButtonResetAction() {
        searchField.clear();
        typeComboBox.getSelectionModel().selectFirst();
        directionComboBox.getSelectionModel().selectFirst();
        departureDatePicker.setValue(null);
        specialSeatsCheckBox.setSelected(false);

        filteredRuns.setPredicate(TrainRunFilter.NONE);
        tableAdapter.clearSelection();
    }

    private TrainRunFilter currentFilter() {
        return new TrainRunFilter(
                searchField.getText(),
                typeComboBox.getValue(),
                directionComboBox.getValue(),
                departureDatePicker.getValue(),
                specialSeatsCheckBox.isSelected());
    }
}