// Energy Monitoring business logic
package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.dao.EnergyMeterDAO;
import com.urbantech.smartcity360.dao.EnergyReadingDAO;
import com.urbantech.smartcity360.dao.ZoneDAO;
import com.urbantech.smartcity360.dto.MeterForm;
import com.urbantech.smartcity360.dto.MeterStats;
import com.urbantech.smartcity360.dto.SendReadingForm;
import com.urbantech.smartcity360.exception.ResourceNotFoundException;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.EnergyMeterEntity;
import com.urbantech.smartcity360.model.EnergyReadingEntity;
import com.urbantech.smartcity360.model.ZoneEntity;
import com.urbantech.smartcity360.model.enums.OperationalStatus;
import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.model.enums.UserRole;
import com.urbantech.smartcity360.model.enums.ZoneType;
import com.urbantech.smartcity360.util.AppConstants;
import com.urbantech.smartcity360.util.InputParser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class EnergyMonitoringService {

    private static final Set<UserRole> MANAGER_ROLES = EnumSet.of(UserRole.ADMIN, UserRole.CITY_MANAGER);
    private static final Pattern METER_CODE_PATTERN = Pattern.compile("^[A-Z0-9_-]{3,30}$");
    private static final double DEFAULT_RATED_LOAD_KW = 50;
    private static final double MIN_LOAD_FACTOR = 0.35;
    private static final double MAX_LOAD_FACTOR = 0.85;
    private static final double VOLTAGE_VARIATION = 6;

    private final EnergyMeterDAO meterDAO;
    private final EnergyReadingDAO readingDAO;
    private final ZoneDAO zoneDAO;
    private final EnergyStreamService streamService;
    private final StreamPayloadDecoder decoder;

    public EnergyMonitoringService() {
        this(new EnergyMeterDAO(), new EnergyReadingDAO(), new ZoneDAO(),
                new EnergyStreamService(), new StreamPayloadDecoder());
    }

    public EnergyMonitoringService(EnergyMeterDAO meterDAO, EnergyReadingDAO readingDAO, ZoneDAO zoneDAO,
                                   EnergyStreamService streamService, StreamPayloadDecoder decoder) {
        this.meterDAO = meterDAO;
        this.readingDAO = readingDAO;
        this.zoneDAO = zoneDAO;
        this.streamService = streamService;
        this.decoder = decoder;
    }

    public boolean canManageMeters(UserRole role) {
        return MANAGER_ROLES.contains(role);
    }


    public EnergyOverview getOverview() {
        long readings = readingDAO.count();
        long secured = readingDAO.countSecured();
        int percent = readings == 0 ? 0 : (int) Math.round(secured * 100.0 / readings);
        return new EnergyOverview(meterDAO.count(), meterDAO.countByStatus(OperationalStatus.ACTIVE),
                readings, round2(readingDAO.sumKwh()), secured, percent);
    }

    public List<MeterRow> getMeterRows() {
        Map<Long, MeterStats> stats = readingDAO.summarizeByMeter().stream()
                .collect(Collectors.toMap(MeterStats::getMeterId, s -> s));
        return meterDAO.findAllWithZone().stream()
                .map(meter -> MeterRow.of(meter, stats.get(meter.getId())))
                .toList();
    }

    public List<ReadingRow> getRecentReadings(Long meterId) {
        return readingDAO.findRecent(meterId, AppConstants.READING_HISTORY_LIMIT).stream()
                .map(ReadingRow::of)
                .toList();
    }

    public List<ZoneEntity> getBuildingZones() {
        return zoneDAO.findByType(ZoneType.BUILDING);
    }


    public Long sendReading(SendReadingForm form) throws ValidationException {
        List<String> errors = new ArrayList<>();

        EnergyMeterEntity meter = InputParser.parseLong(form.getMeterId())
                .flatMap(meterDAO::findByIdWithZone).orElse(null);
        if (meter == null) {
            errors.add("Select a meter.");
        } else if (meter.getStatus() != OperationalStatus.ACTIVE) {
            errors.add("This meter is not active.");
        }

        Double kwh = InputParser.parseDouble(form.getKwh())
                .filter(v -> v > 0 && v <= AppConstants.MAX_KWH_PER_READING).orElse(null);
        if (kwh == null) {
            errors.add(String.format("Energy must be more than 0 and at most %.0f kWh.", AppConstants.MAX_KWH_PER_READING));
        }

        double voltage = readVoltage(form.getVoltage(), errors);
        Set<SecurityLayer> layers = parseLayers(form.getLayers(), errors);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return storeReading(meter, kwh, voltage, LocalDateTime.now(), layers).getId();
    }

    public int simulate(String[] layerNames) throws ValidationException {
        List<String> errors = new ArrayList<>();
        Set<SecurityLayer> layers = parseLayers(layerNames, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return simulateReadings(layers, LocalDateTime.now());
    }

    public int simulateReadings(Set<SecurityLayer> layers, LocalDateTime time) {
        List<EnergyMeterEntity> activeMeters = meterDAO.findActiveWithZone();
        for (EnergyMeterEntity meter : activeMeters) {
            storeReading(meter, randomKwh(meter), randomVoltage(), time, layers);
        }
        return activeMeters.size();
    }

    private EnergyReadingEntity storeReading(EnergyMeterEntity meter, double kwh, double voltage,
                                             LocalDateTime time, Set<SecurityLayer> layers) {
        SecuredStream secured = streamService.secure(meter.getMeterCode(), kwh, voltage, time, layers);

        EnergyReadingEntity reading = new EnergyReadingEntity();
        reading.setMeter(meter);
        reading.setKwhValue(kwh);
        reading.setVoltage(voltage);
        reading.setReadingTime(time);
        reading.setLayersApplied(secured.getLayers().isEmpty() ? null
                : secured.getLayers().stream().map(Enum::name).collect(Collectors.joining(",")));
        reading.setSecuredPayload(secured.getPayloadBase64());
        return readingDAO.save(reading);
    }


    public StreamInspection inspect(Long readingId) throws ResourceNotFoundException {
        EnergyReadingEntity reading = readingDAO.findByIdWithMeter(readingId)
                .orElseThrow(() -> new ResourceNotFoundException("Reading not found."));
        return decoder.inspect(reading.getId(), reading.getMeter().getMeterCode(),
                reading.getLayersApplied(), reading.getSecuredPayload());
    }

    public void tamperReading(Long readingId) throws ResourceNotFoundException {
        EnergyReadingEntity reading = readingDAO.findById(readingId)
                .orElseThrow(() -> new ResourceNotFoundException("Reading not found."));
        byte[] data = Base64.getDecoder().decode(reading.getSecuredPayload());
        if (data.length > 0) {
            data[data.length / 2] ^= 0x01;
            readingDAO.updateSecuredPayload(readingId, Base64.getEncoder().encodeToString(data));
        }
    }


    public EnergyMeterEntity addMeter(MeterForm form) throws ValidationException {
        List<String> errors = new ArrayList<>();

        String code = InputParser.clean(form.getMeterCode()).toUpperCase();
        if (!METER_CODE_PATTERN.matcher(code).matches()) {
            errors.add("Meter code must be 3-30 characters (letters, numbers, '-' or '_').");
        } else if (meterDAO.existsByMeterCode(code)) {
            errors.add("Meter code already exists.");
        }

        ZoneEntity zone = InputParser.parseLong(form.getZoneId()).flatMap(zoneDAO::findById).orElse(null);
        if (zone == null) {
            errors.add("Select the building where this meter is installed.");
        } else if (zone.getZoneType() != ZoneType.BUILDING) {
            errors.add("Meters can only be installed in buildings.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        EnergyMeterEntity meter = new EnergyMeterEntity();
        meter.setMeterCode(code);
        meter.setZone(zone);
        meter.setStatus(OperationalStatus.ACTIVE);
        meter.setInstalledDate(LocalDate.now());
        return meterDAO.save(meter);
    }


    private Set<SecurityLayer> parseLayers(String[] names, List<String> errors) {
        Set<SecurityLayer> layers = EnumSet.noneOf(SecurityLayer.class);
        if (names == null) {
            return layers;
        }
        for (String name : names) {
            try {
                layers.add(SecurityLayer.valueOf(name));
            } catch (IllegalArgumentException e) {
                errors.add("Unknown security layer: " + name);
            }
        }
        return layers;
    }

    private double readVoltage(String text, List<String> errors) {
        if (InputParser.clean(text).isEmpty()) {
            return AppConstants.DEFAULT_VOLTAGE;
        }
        Optional<Double> parsed = InputParser.parseDouble(text)
                .filter(v -> v >= AppConstants.MIN_VOLTAGE && v <= AppConstants.MAX_VOLTAGE);
        if (parsed.isEmpty()) {
            errors.add(String.format("Voltage must be between %.0f and %.0f V.",
                    AppConstants.MIN_VOLTAGE, AppConstants.MAX_VOLTAGE));
            return AppConstants.DEFAULT_VOLTAGE;
        }
        return parsed.get();
    }

    private double randomKwh(EnergyMeterEntity meter) {
        Double rated = meter.getZone().getRatedLoadKw();
        double base = rated == null || rated <= 0 ? DEFAULT_RATED_LOAD_KW : rated;
        return round2(base * ThreadLocalRandom.current().nextDouble(MIN_LOAD_FACTOR, MAX_LOAD_FACTOR));
    }

    private double randomVoltage() {
        return Math.round((AppConstants.DEFAULT_VOLTAGE
                + ThreadLocalRandom.current().nextDouble(-VOLTAGE_VARIATION, VOLTAGE_VARIATION)) * 10) / 10.0;
    }

    private double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }
}