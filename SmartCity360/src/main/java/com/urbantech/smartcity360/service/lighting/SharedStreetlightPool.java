package com.urbantech.smartcity360.service.lighting;
//Flyweight pattern: Shared Context Pool
import com.urbantech.smartcity360.model.StreetlightSpecEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public final class SharedStreetlightPool {

    private record Key(long specId, String specCode, String modelName, int wattage,
                       String bulbType, int colorTemperatureK, int lifespanHours) { }

    private static final Map<Key, SharedStreetlight> pool = new ConcurrentHashMap<>();

    private SharedStreetlightPool() {
    }

    public static SharedStreetlight getSharedStreetlight(long specId, String specCode, String modelName, int wattage,
                                                         String bulbType, int colorTemperatureK, int lifespanHours) {
        Key key = new Key(specId, specCode, modelName, wattage, bulbType, colorTemperatureK, lifespanHours);
        return pool.computeIfAbsent(key, k -> new SharedStreetlight(specId, specCode, modelName, wattage,
                bulbType, colorTemperatureK, lifespanHours));
    }

    public static SharedStreetlight getSharedStreetlight(StreetlightSpecEntity spec) {
        return getSharedStreetlight(spec.getId(), spec.getSpecCode(), spec.getModelName(), spec.getWattage(),
                spec.getBulbType(), valueOrZero(spec.getColorTemperatureK()), valueOrZero(spec.getLifespanHours()));
    }

    public static List<SharedStreetlight> getAll() {
        return pool.values().stream()
                .sorted(Comparator.comparingInt(SharedStreetlight::getWattage))
                .toList();
    }

    public static int getPoolSize() {
        return pool.size();
    }

    private static int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}