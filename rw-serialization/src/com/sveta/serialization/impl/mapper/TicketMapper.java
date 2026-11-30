package com.sveta.serialization.impl.mapper;

import com.sveta.route.TrainRun;
import com.sveta.serialization.impl.dto.TicketSerializationDto;
import com.sveta.tickets.Ticket;
import com.sveta.train.carriage.Carriage;
import lombok.NonNull;

import static main.java.com.sveta.utils.ObjectUtils.applyIfNotNull;

public class TicketMapper {
    public static TicketSerializationDto toDto(@NonNull Ticket ticket) {
        TrainRun run = ticket.trainRun();
        Integer index = (run != null && ticket.carriage() != null)
                ? run.getTrain().getCarriages().indexOf(ticket.carriage())
                : null;
        return TicketSerializationDto.builder()
                .passengerName(ticket.passengerName())
                .price(ticket.price())
                .carriageIndex(index)
                .departureStation(applyIfNotNull(ticket.departureStation(), StationMapper::toDto))
                .arrivalStation(applyIfNotNull(ticket.arrivalStation(), StationMapper::toDto))
                .carriage(applyIfNotNull(ticket.carriage(), TrainMapper::carriageToDto))
                .seat(applyIfNotNull(ticket.seat(), SeatMapper::toDto))
                .build();
    }

    public static @NonNull Ticket toDomain(
            @NonNull TicketSerializationDto dto,
            @NonNull TrainRun trainRun
    ) {
        Carriage carriage = resolveCarriage(dto, trainRun);
        return Ticket.builder()
                .passengerName(dto.getPassengerName())
                .price(dto.getPrice())
                .departureStation(applyIfNotNull(dto.getDepartureStation(), StationMapper::toDomain))
                .arrivalStation(applyIfNotNull(dto.getArrivalStation(), StationMapper::toDomain))
                .carriage(carriage)
                .seat(applyIfNotNull(dto.getSeat(), SeatMapper::toDomain))
                .trainRun(trainRun)
                .build();
    }

    private static Carriage resolveCarriage(TicketSerializationDto dto, TrainRun run) {
        Integer index = dto.getCarriageIndex();
        if (index != null && run.getTrain() != null
                && index >= 0 && index < run.getTrain().getCarriageCount()) {
            return run.getTrain().getCarriages().get(index);
        }
        return applyIfNotNull(dto.getCarriage(), TrainMapper::carriageToDomain);
    }
}