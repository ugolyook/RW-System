package com.sveta.javafx.table;

import com.sveta.route.TrainRun;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

import java.util.function.Consumer;
import java.util.function.Function;

public final class TrainTableAdapter {
    private final TableView<TrainRun> table;

    public TrainTableAdapter(
            TableView<TrainRun> table,
            TableColumn<TrainRun, Integer> numberColumn,
            TableColumn<TrainRun, String> routeColumn,
            TableColumn<TrainRun, String> typeColumn,
            TableColumn<TrainRun, String> departureColumn,
            TableColumn<TrainRun, Integer> freeSeatsColumn
    ) {
        this.table = table;

        bindColumn(numberColumn, TrainRunView::numberValue);
        bindColumn(routeColumn, TrainRunView::route);
        bindColumn(typeColumn, TrainRunView::typeLabel);
        bindColumn(departureColumn, TrainRunView::departure);
        bindColumn(freeSeatsColumn, TrainRunView::freeSeats);
    }

    public void setItems(ObservableList<TrainRun> items) {
        SortedList<TrainRun> sorted = new SortedList<>(items);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
    }

    public ObservableValue<TrainRun> selectedProperty() {
        return table.getSelectionModel().selectedItemProperty();
    }

    public void onRowDoubleClick(Consumer<TrainRun> action) {
        table.setRowFactory(tv -> {
            TableRow<TrainRun> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    action.accept(row.getItem());
                }
            });
            return row;
        });
    }

    public void clearSelection() {
        table.getSelectionModel().clearSelection();
    }

    private static <V> void bindColumn(
            TableColumn<TrainRun, V> column,
            Function<TrainRun, V> mapper
    ) {
        column.setSortable(true);
        column.setCellValueFactory(cd ->
                new ReadOnlyObjectWrapper<>(mapper.apply(cd.getValue()))
        );
    }
}