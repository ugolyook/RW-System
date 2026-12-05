package com.sveta.javafx.ticket;

import com.sveta.exeptions.CashierExceptions;
import com.sveta.javafx.table.TrainRunView;
import com.sveta.route.Station;
import com.sveta.route.TrainRun;
import com.sveta.tickets.Cashier;
import com.sveta.tickets.SearchResult;
import com.sveta.tickets.Ticket;
import com.sveta.tickets.TicketSearchRequirement;
import com.sveta.tickets.TicketSearchService;
import com.sveta.tickets.calculate.BaseTicketPriceCalculator;
import com.sveta.train.carriage.Carriage;
import com.sveta.train.carriage.passenger.models.SeatType;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class TicketDialogController {
    @FXML
    private Label headerLabel;
    @FXML
    private TextField passengerField;
    @FXML
    private ComboBox<Carriage> carriageBox;
    @FXML
    private ComboBox<SeatType> seatTypeBox;
    @FXML
    private ListView<SearchResult> seatList;
    @FXML
    private Label priceLabel;
    @FXML
    private Button buyButton;

    private final TicketSearchService searchService = new TicketSearchService();
    private final BaseTicketPriceCalculator calculator = new BaseTicketPriceCalculator();
    private final Cashier cashier = new Cashier(calculator);

    private TrainRun run;
    private Station departure;
    private Station arrival;
    private Consumer<Ticket> onPurchased;
    private Map<Carriage, List<SearchResult>> resultsByCarriage = new LinkedHashMap<>();

    public static void open(Window owner, TrainRun run, Consumer<Ticket> onPurchased) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    TicketDialogController.class.getResource("/com.sveta.javafx/ticket-dialog.fxml"));
            Parent content = loader.load();

            TicketDialogController controller = loader.getController();
            controller.init(run, onPurchased);

            Stage stage = new Stage();
            stage.setTitle("Buy ticket");
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setScene(new Scene(content));
            stage.sizeToScene();
            stage.showAndWait();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void init(TrainRun run, Consumer<Ticket> onPurchased) {
        this.run = run;
        this.onPurchased = onPurchased;

        var stops = run.getRoute().stops();
        departure = stops.getFirst();
        arrival = stops.getLast();

        headerLabel.setText("№ " + run.getTrain().getTrainNumber()
                + " · " + departure.stationName() + " → " + arrival.stationName()
                + " · " + run.getDepartureTime().format(TrainRunView.TIME));

        carriageBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Carriage carriage) {
                if (carriage == null) {
                    return "";
                }
                int index = run.getTrain().getCarriages().indexOf(carriage);
                return "Carriage " + (index + 1) + " · "
                        + carriage.getClass().getSimpleName().replace("Carriage", "");
            }

            @Override
            public Carriage fromString(String string) {
                return null;
            }
        });

        seatList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(SearchResult item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                BigDecimal price = calculator.calculatePrice(item, departure, arrival);
                setText("Seat place " + item.seat().number()
                        + " · " + item.seat().type()
                        + " · " + price.toPlainString() + " BYN");
            }
        });

        carriageBox.valueProperty().addListener((obs, old, value) -> onCarriageChanged());
        seatTypeBox.valueProperty().addListener((obs, old, value) -> refreshSeats());
        seatList.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, value) -> updatePrice());

        reloadSeats();
        updatePrice();
    }

    private void reloadSeats() {
        List<SearchResult> results = searchService.searchSeats(
                List.of(run),
                TicketSearchRequirement.builder()
                        .trainRun(run)
                        .train(run.getTrain())
                        .route(run.getRoute())
                        .build());

        resultsByCarriage = results.stream().collect(Collectors.groupingBy(
                SearchResult::carriage, LinkedHashMap::new, Collectors.toList()));

        carriageBox.getItems().setAll(resultsByCarriage.keySet());
        carriageBox.getSelectionModel().selectFirst();
        onCarriageChanged();
    }

    private void onCarriageChanged() {
        Carriage carriage = carriageBox.getValue();
        List<SearchResult> seats = resultsByCarriage.getOrDefault(carriage, List.of());

        List<SeatType> types = seats.stream()
                .map(result -> result.seat().type())
                .distinct()
                .toList();

        seatTypeBox.getItems().setAll(types);
        seatTypeBox.getSelectionModel().selectFirst();
        refreshSeats();
    }

    private void refreshSeats() {
        Carriage carriage = carriageBox.getValue();
        SeatType type = seatTypeBox.getValue();

        List<SearchResult> seats = resultsByCarriage.getOrDefault(carriage, List.of()).stream()
                .filter(result -> type == null || result.seat().type() == type)
                .sorted(Comparator.comparingInt(result -> result.seat().number()))
                .toList();

        seatList.getItems().setAll(seats);
        if (!seats.isEmpty()) {
            seatList.getSelectionModel().selectFirst();
        } else {
            seatList.getSelectionModel().clearSelection();
        }
        updatePrice();
    }

    private void updatePrice() {
        SearchResult result = seatList.getSelectionModel().getSelectedItem();
        if (result == null) {
            priceLabel.setText("—");
            buyButton.setDisable(true);
            return;
        }
        priceLabel.setText(calculator.calculatePrice(result, departure, arrival).toPlainString() + " BYN");
        buyButton.setDisable(false);
    }

    @FXML
    private void onBuyAction() {
        SearchResult result = seatList.getSelectionModel().getSelectedItem();
        String passenger = passengerField.getText() == null ? "" : passengerField.getText().trim();

        if (result == null) {
            showWarning("Choose you're place ");
            return;
        }
        if (passenger.isEmpty()) {
            showWarning("Enter passenger name.");
            return;
        }

        try {
            Ticket ticket = cashier.issueTicket(passenger, result, departure, arrival);
            onPurchased.accept(ticket);
            closeDialog();
        } catch (CashierExceptions.OccupiedSeatException e) {
            showWarning("This place already be taken, choose another one");
            reloadSeats();
        }
    }

    @FXML
    private void onCancelAction() {
        closeDialog();
    }

    private void closeDialog() {
        ((Stage) buyButton.getScene().getWindow()).close();
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }
}
