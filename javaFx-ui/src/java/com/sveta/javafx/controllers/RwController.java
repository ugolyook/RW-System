package com.sveta.javafx.controllers;

import com.sveta.javafx.ScheduleStorageFacade;
import com.sveta.javafx.table.TrainRunFilter;
import com.sveta.javafx.table.TrainRunView;
import com.sveta.javafx.table.TrainTableAdapter;
import com.sveta.route.Directions;
import com.sveta.route.TrainRun;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import com.sveta.serialization.CoreEntitySerializationException;
import com.sveta.serialization.CoreState;
import javafx.scene.control.Alert;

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

    private Stage infoStage;
    private TrainTableAdapter tableAdapter;
    private final ScheduleStorageFacade storage = new ScheduleStorageFacade();

    @FXML
    private TableView<TrainRun> trainTable;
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
        configureCombos();
        configureTable();
        loadFromStorage();
    }

    private void openInfoWindow() {
        if (infoStage == null) {
            createInfoStage();
        }
        infoStage.show();
        infoStage.toFront();
    }

    private void createInfoStage() {
        infoStage = InfoController.open(
                root.getScene().getWindow(),
                tableAdapter.selectedProperty());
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