package com.sveta.javafx;

import com.sveta.route.TrainRun;
import com.sveta.serialization.CoreSerializer;
import com.sveta.serialization.CoreState;
import com.sveta.serialization.impl.config.SerializationConfig;
import com.sveta.serialization.impl.serializer.core.BaseCoreSerializer;
import com.sveta.serialization.impl.serializer.javaIo.SerializerFactory;
import com.sveta.train.Train;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ScheduleStorageFacade {
    private final CoreSerializer serializer;

    public ScheduleStorageFacade() {
        this(SerializationConfig.defaultConfig());
    }

    public ScheduleStorageFacade(SerializationConfig config) {
        this.serializer = new BaseCoreSerializer(SerializerFactory.createAll(), config);
    }

    public CoreState load() {
        return serializer.load();
    }

    public void save(List<TrainRun> runs) {
        Map<Integer, Train> uniqueTrains = new LinkedHashMap<>();
        for (TrainRun run : runs) {
            uniqueTrains.putIfAbsent(run.getTrain().getTrainNumber(), run.getTrain());
        }
        serializer.save(new CoreState(runs, new ArrayList<>(uniqueTrains.values())));
    }
}