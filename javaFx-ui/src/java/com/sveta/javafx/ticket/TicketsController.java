package com.sveta.javafx.ticket;

import com.sveta.route.TrainRun;
import com.sveta.tickets.Ticket;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Function;

public final class TicketsController {
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private TableView<Ticket> ticketsTable;
    @FXML private TableColumn<Ticket, String> passengerColumn;
    @FXML private TableColumn<Ticket, Integer> trainColumn;
    @FXML private TableColumn<Ticket, String> routeColumn;
    @FXML private TableColumn<Ticket, String> departureColumn;
    @FXML private TableColumn<Ticket, String> carriageColumn;
    @FXML private TableColumn<Ticket, Integer> seatColumn;
    @FXML private TableColumn<Ticket, String> typeColumn;
    @FXML private TableColumn<Ticket, String> priceColumn;
    @FXML private Button deleteButton;

    private final ObservableList<Ticket> tickets = FXCollections.observableArrayList();
    private ObservableList<TrainRun> runs;
    private Consumer<Ticket> onDelete;

    public record TicketsWindow(Stage stage, TicketsController controller) {}

    public static TicketsWindow open(
            Window owner,
            ObservableList<TrainRun> runs,
            Consumer<Ticket> onDelete
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    TicketsController.class.getResource("/com.sveta.javafx/tickets.fxml"));
            Parent content = loader.load();

            TicketsController controller = loader.getController();
            controller.bind(runs, onDelete);

            Stage stage = new Stage();
            stage.setTitle("My tickets");
            stage.initOwner(owner);
            stage.setScene(new Scene(content));
            stage.sizeToScene();
            return new TicketsWindow(stage, controller);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void bind(ObservableList<TrainRun> runs, Consumer<Ticket> onDelete) {
        this.runs = runs;
        this.onDelete = onDelete;

        bindColumn(passengerColumn, Ticket::passengerName);
        bindColumn(trainColumn, ticket -> ticket.trainRun().getTrain().getTrainNumber());
        bindColumn(routeColumn, this::route);
        bindColumn(departureColumn,
                ticket -> ticket.trainRun().getDepartureTime().format(DATE_TIME));
        bindColumn(carriageColumn, this::getCarriage);
        bindColumn(seatColumn,
                ticket -> ticket.seat() == null ? null : ticket.seat().number());
        bindColumn(typeColumn,
                ticket -> ticket.seat() == null ? "—" : ticket.seat().type().name());
        bindColumn(priceColumn,
                ticket -> ticket.price() == null ? "—" : ticket.price().toPlainString() + " BYN");

        ticketsTable.setItems(tickets);
        ticketsTable.setPlaceholder(new Label("No tickets purchased yet"));
        deleteButton.disableProperty().bind(
                ticketsTable.getSelectionModel().selectedItemProperty().isNull());

        refresh();
    }

    public void refresh() {
        tickets.setAll(runs.stream()
                .flatMap(run -> run.getTickets().stream())
                .sorted(Comparator
                        .comparing((Ticket ticket) -> ticket.trainRun().getDepartureTime())
                        .thenComparing(Ticket::passengerName, String.CASE_INSENSITIVE_ORDER))
                .toList());
    }

    @FXML
    private void onDeleteAction() {
        Ticket ticket = ticketsTable.getSelectionModel().getSelectedItem();
        if (ticket == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete ticket");
        confirmation.setHeaderText("Delete this ticket?");
        confirmation.setContentText(
                "Passenger: " + ticket.passengerName()
                        + "\nTrain: " + ticket.trainRun().getTrain().getTrainNumber()
                        + "\nSeat: " + (ticket.seat() == null ? "—" : ticket.seat().number()));
        confirmation.initOwner(ticketsTable.getScene().getWindow());

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        onDelete.accept(ticket);
        refresh();
    }

    @FXML
    private void onCloseAction() {
        ((Stage) ticketsTable.getScene().getWindow()).close();
    }

    private String route(Ticket ticket) {
        if (ticket.departureStation() != null && ticket.arrivalStation() != null) {
            return ticket.departureStation().stationName()
                    + " → " + ticket.arrivalStation().stationName();
        }
        return "";
    }

    private String getCarriage(Ticket ticket) {
        if (ticket.carriage() == null) {
            return "—";
        }
        String type = ticket.carriage().getClass().getSimpleName().replace("Carriage", "");
        int index = ticket.trainRun().getTrain().getCarriages().indexOf(ticket.carriage());
        return index >= 0 ? "Carriage " + (index + 1) + " · " + type : type;
    }

    private static <V> void bindColumn(
            TableColumn<Ticket, V> column,
            Function<Ticket, V> mapper
    ) {
        column.setCellValueFactory(cd ->
                new ReadOnlyObjectWrapper<>(mapper.apply(cd.getValue())));
    }
}
