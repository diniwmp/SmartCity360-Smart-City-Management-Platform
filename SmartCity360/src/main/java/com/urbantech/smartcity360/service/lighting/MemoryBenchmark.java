package com.urbantech.smartcity360.service.lighting;

import com.urbantech.smartcity360.model.StreetlightSpecEntity;
import com.urbantech.smartcity360.model.enums.DeviceStatus;

import java.util.ArrayList;
import java.util.List;


public class MemoryBenchmark {

    private static final Object LOCK = new Object();
    private static final int GC_ROUNDS = 3;
    private static final double COORDINATE_STEP = 0.00001;

    private static final long DEPLOYED_LIGHT_BYTES = 56;
    private static final long NAIVE_LIGHT_BYTES = 80;
    private static final long SHARED_OBJECT_BYTES = 48;
    private static final long STRING_OBJECT_BYTES = 24;
    private static final long ARRAY_HEADER_BYTES = 16;
    private static final long ALIGNMENT = 8;
    private static final int OBJECTS_PER_SPEC_DATA = 7;

    private static final List<Long> SCALING_COUNTS = List.of(1_000L, 10_000L, 50_000L, 100_000L, 1_000_000L);

    private record Measurement(long objects, long estimatedBytes, long measuredBytes, long millis) { }

    public MemoryComparison compare(int count, List<StreetlightSpecEntity> specs) {
        synchronized (LOCK) {
            Measurement without = measureWithoutFlyweight(count, specs);
            Measurement with = measureWithFlyweight(count, specs);
            return new MemoryComparison(count, specs.size(),
                    without.objects(), with.objects(),
                    without.estimatedBytes(), with.estimatedBytes(),
                    without.measuredBytes(), with.measuredBytes(),
                    without.millis(), with.millis());
        }
    }

    public List<ScalingRow> estimateScaling(List<StreetlightSpecEntity> specs) {
        double averageStrings = specs.stream().mapToLong(this::specStringBytes).average().orElse(0);
        long poolBytes = specs.stream().mapToLong(spec -> SHARED_OBJECT_BYTES + specStringBytes(spec)).sum();

        return SCALING_COUNTS.stream()
                .map(count -> new ScalingRow(count,
                        Math.round(count * (NAIVE_LIGHT_BYTES + averageStrings)),
                        count * DEPLOYED_LIGHT_BYTES + poolBytes))
                .toList();
    }


    private Measurement measureWithoutFlyweight(int count, List<StreetlightSpecEntity> specs) {
        long before = usedMemory();
        long start = System.nanoTime();

        List<NaiveStreetlight> lights = new ArrayList<>(count);
        long estimated = 0;
        for (int i = 0; i < count; i++) {
            StreetlightSpecEntity spec = specs.get(i % specs.size());
            lights.add(new NaiveStreetlight(i, i * COORDINATE_STEP, i * COORDINATE_STEP, DeviceStatus.ON, spec));
            estimated += NAIVE_LIGHT_BYTES + specStringBytes(spec);
        }

        long millis = (System.nanoTime() - start) / 1_000_000;
        long measured = Math.max(0, usedMemory() - before);
        return new Measurement((long) lights.size() * OBJECTS_PER_SPEC_DATA, estimated, measured, millis);
    }


    private Measurement measureWithFlyweight(int count, List<StreetlightSpecEntity> specs) {
        long before = usedMemory();
        long start = System.nanoTime();

        List<DeployedStreetlight> lights = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            lights.add(new DeployedStreetlight(i, 0, i * COORDINATE_STEP, i * COORDINATE_STEP,
                    DeviceStatus.ON, DeviceStatus.ON.getBrightnessPercent(), specs.get(i % specs.size())));
        }

        long millis = (System.nanoTime() - start) / 1_000_000;
        long measured = Math.max(0, usedMemory() - before);

        long poolBytes = SharedStreetlightPool.getAll().stream()
                .mapToLong(shared -> SHARED_OBJECT_BYTES
                        + stringBytes(shared.getSpecCode(), shared.getModelName(), shared.getBulbType()))
                .sum();
        long estimated = (long) lights.size() * DEPLOYED_LIGHT_BYTES + poolBytes;
        long objects = lights.size() + (long) SharedStreetlightPool.getPoolSize() * OBJECTS_PER_SPEC_DATA;
        return new Measurement(objects, estimated, measured, millis);
    }


    private long usedMemory() {
        Runtime runtime = Runtime.getRuntime();
        for (int i = 0; i < GC_ROUNDS; i++) {
            System.gc();
        }
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private long specStringBytes(StreetlightSpecEntity spec) {
        return stringBytes(spec.getSpecCode(), spec.getModelName(), spec.getBulbType());
    }

    private long stringBytes(String... values) {
        long total = 0;
        for (String value : values) {
            total += align(STRING_OBJECT_BYTES) + align(ARRAY_HEADER_BYTES + value.length());
        }
        return total;
    }

    private long align(long bytes) {
        return (bytes + ALIGNMENT - 1) / ALIGNMENT * ALIGNMENT;
    }
}