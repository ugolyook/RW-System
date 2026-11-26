package com.sveta.javafx;

import com.sveta.serialization.CoreSerializer;
import com.sveta.serialization.CoreState;
import com.sveta.serialization.impl.config.SerializationConfig;
import com.sveta.serialization.impl.serializer.core.BaseCoreSerializer;
import com.sveta.serialization.impl.serializer.javaIo.SerializerFactory;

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
}