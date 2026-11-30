package com.sveta.javafx.table;

import com.sveta.locomotive.Locomotive;
import com.sveta.route.Station;
import com.sveta.route.TrainRun;
import com.sveta.train.carriage.passenger.PassengerCarriage;
import com.sveta.train.carriage.passenger.models.SeatType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class TrainRunView {
    public static final String PASSENGER = "Passenger";
    public static final String EXPRESS = "Express";
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private static final String EMPTY = "—";

    public static String number(TrainRun run) {
        return String.valueOf(run.getTrain().getTrainNumber());
    }

    public static int numberValue(TrainRun run) {
        return run.getTrain().getTrainNumber();
    }

    public static String route(TrainRun run) {
        var stops = run.getRoute().stops();
        if (stops.isEmpty()) {
            return "";
        }
        return stops.getFirst().stationName() + " → " + stops.getLast().stationName();
    }

    public static String typeLabel(TrainRun run) {
        return run.isExpress() ? EXPRESS : PASSENGER;
    }

    public static String departure(TrainRun run) {
        return run.getDepartureTime().format(TIME);
    }

    public static int freeSeats(TrainRun run) {
        return Math.max(0, run.getTrain().getTotalPassengerCap() - run.getTickets().size());
    }

    public static boolean hasSpecialSeats(TrainRun run) {
        return run.getTrain().getCarriages().stream()
                .filter(PassengerCarriage.class::isInstance)
                .map(PassengerCarriage.class::cast)
                .flatMap(carriage -> carriage.getAllSeats().stream())
                .anyMatch(seat -> seat.type() == SeatType.BICYCLE
                        || seat.type() == SeatType.PET);
    }

    public static String selectedText(TrainRun run) {
        if (run == null) {
            return EMPTY;
        }
        return "№ " + number(run) + "\n"
                + route(run) + "\n"
                + departure(run) + " · " + typeLabel(run);
    }

    public static String direction(TrainRun run) {
        return run.getRoute().direction().name();
    }

    public static String stations(TrainRun run) {
        return run.getRoute().stops().stream()
                .map(Station::stationName)
                .collect(Collectors.joining(" · "));
    }

    public static int capacity(TrainRun run) {
        return run.getTrain().getTotalPassengerCap();
    }

    public static int soldTickets(TrainRun run) {
        return run.getTickets().size();
    }

    public static int specialSeats(TrainRun run) {
        return (int) run.getTrain().getCarriages().stream()
                .filter(PassengerCarriage.class::isInstance)
                .map(PassengerCarriage.class::cast)
                .flatMap(c -> c.getAllSeats().stream())
                .filter(s -> s.type() == SeatType.BICYCLE || s.type() == SeatType.PET)
                .count();
    }

    public static String composition(TrainRun run) {
        Map<String, Long> byType = run.getTrain().getCarriages().stream()
                .collect(Collectors.groupingBy(
                        c -> c.getClass().getSimpleName().replace("Carriage", "").toLowerCase(),
                        LinkedHashMap::new,
                        Collectors.counting()));
        return byType.entrySet().stream()
                .map(e -> e.getKey() + " ×" + e.getValue())
                .collect(Collectors.joining(", "));
    }

    public static String locomotive(TrainRun run) {
        Locomotive l = run.getTrain().getLocomotive();
        if (l == null) return EMPTY;
        return l.model() + " · " + l.power() + " kW · " + l.maxSpeed() + " km/h";
    }
}