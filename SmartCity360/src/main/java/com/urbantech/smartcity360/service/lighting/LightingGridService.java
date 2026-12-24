package com.urbantech.smartcity360.service.lighting;
//Flyweight pattern: Client

import com.urbantech.smartcity360.dao.StreetlightDAO;
import com.urbantech.smartcity360.dao.StreetlightSpecDAO;
import com.urbantech.smartcity360.dao.ZoneDAO;
import com.urbantech.smartcity360.dto.StreetlightInsertRow;
import com.urbantech.smartcity360.exception.ResourceNotFoundException;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.StreetlightEntity;
import com.urbantech.smartcity360.model.StreetlightSpecEntity;
import com.urbantech.smartcity360.model.ZoneEntity;
import com.urbantech.smartcity360.model.enums.DeviceStatus;
import com.urbantech.smartcity360.model.enums.UserRole;
import com.urbantech.smartcity360.model.enums.ZoneType;
import com.urbantech.smartcity360.util.AppConstants;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;


public class LightingGridService {

    private static final Set<UserRole> MANAGER_ROLES = EnumSet.of(UserRole.ADMIN, UserRole.CITY_MANAGER);
    private static final int INSTALL_CHUNK_SIZE = 2_000;

    private static final double BASE_LATITUDE = 6.9271;
    private static final double BASE_LONGITUDE = 79.8612;
    private static final double STREET_SPACING_DEGREES = 0.004;
    private static final double STREET_JITTER_DEGREES = 0.0015;
    private static final int STREETS_PER_ROW = 3;

    private static final int ON_UPPER_PERCENT = 90;
    private static final int DIM_UPPER_PERCENT = 95;
    private static final int OFF_UPPER_PERCENT = 98;
    private static final int PERCENT_BOUND = 100;

    private final StreetlightDAO lightDAO;
    private final StreetlightSpecDAO specDAO;
    private final ZoneDAO zoneDAO;
    private final MemoryBenchmark benchmark;

    public LightingGridService() {
        this(new StreetlightDAO(), new StreetlightSpecDAO(), new ZoneDAO(), new MemoryBenchmark());
    }

    public LightingGridService(StreetlightDAO lightDAO, StreetlightSpecDAO specDAO, ZoneDAO zoneDAO,
                               MemoryBenchmark benchmark) {
        this.lightDAO = lightDAO;
        this.specDAO = specDAO;
        this.zoneDAO = zoneDAO;
        this.benchmark = benchmark;
    }

    public boolean canManage(UserRole role) {
        return MANAGER_ROLES.contains(role);
    }


    public StreetlightOverview getOverview() {
        Map<DeviceStatus, Long> counts = lightDAO.countByStatus();
        long on = counts.getOrDefault(DeviceStatus.ON, 0L);
        long dim = counts.getOrDefault(DeviceStatus.DIM, 0L);
        long off = counts.getOrDefault(DeviceStatus.OFF, 0L);
        long faulty = counts.getOrDefault(DeviceStatus.FAULTY, 0L);
        return new StreetlightOverview(on + dim + off + faulty, on, dim, off, faulty, on + dim,
                lightDAO.sumPowerWatts() / 1000.0);
    }

    public List<SpecRow> getSpecRows() {
        Map<Long, Long> usage = specDAO.usageCounts();
        return specDAO.findAll().stream()
                .map(entity -> SharedStreetlightPool.getSharedStreetlight(entity))
                .sorted(Comparator.comparingInt(SharedStreetlight::getWattage))
                .map(shared -> SpecRow.of(shared, usage.getOrDefault(shared.getSpecId(), 0L)))
                .toList();
    }

    public StreetlightPage getPage(String statusFilter, Long zoneId, int requestedPage) {
        DeviceStatus status = parseStatus(statusFilter);
        long total = lightDAO.countFiltered(status, zoneId);
        int pageSize = AppConstants.STREETLIGHT_PAGE_SIZE;
        int pages = (int) Math.max(1, (total + pageSize - 1) / pageSize);
        int page = Math.min(Math.max(requestedPage, 1), pages);

        List<StreetlightRow> rows = lightDAO.findPage(status, zoneId, (page - 1) * pageSize, pageSize).stream()
                .map(this::toRow)
                .toList();

        String streetName = zoneId == null ? "" : zoneDAO.findById(zoneId)
                .filter(zone -> zone.getZoneType() == ZoneType.STREET)
                .map(ZoneEntity::getName)
                .orElse("");

        return new StreetlightPage(rows, page, pages, total, status == null ? "" : status.name(),
                zoneId == null ? "" : String.valueOf(zoneId), streetName);
    }

    public List<ZoneEntity> getStreetZones() {
        return zoneDAO.findByType(ZoneType.STREET);
    }

    public List<ScalingRow> getScalingEstimate() {
        List<StreetlightSpecEntity> specs = specDAO.findAll();
        return specs.isEmpty() ? List.of() : benchmark.estimateScaling(specs);
    }

    private StreetlightRow toRow(StreetlightEntity entity) {
        ZoneEntity zone = entity.getZone();
        DeployedStreetlight light = new DeployedStreetlight(entity.getId(), zone == null ? 0 : zone.getId(),
                entity.getLatitude(), entity.getLongitude(), entity.getStatus(), entity.getBrightnessPercent(),
                entity.getSpec());
        return StreetlightRow.of(light, zone == null ? "-" : zone.getName());
    }


    public int installLights(int count) throws ValidationException {
        requireOption(count, AppConstants.LIGHT_INSTALL_OPTIONS);

        List<StreetlightSpecEntity> specs = specDAO.findAll();
        List<ZoneEntity> streets = zoneDAO.findByType(ZoneType.STREET);
        if (specs.isEmpty() || streets.isEmpty()) {
            throw new ValidationException(List.of("Lamp types and at least one street are needed before adding lights."));
        }

        int installed = 0;
        while (installed < count) {
            int chunk = Math.min(INSTALL_CHUNK_SIZE, count - installed);
            List<DeployedStreetlight> lights = createDeployments(chunk, installed, specs, streets);
            lightDAO.insertBatch(toInsertRows(lights));
            installed += chunk;
        }
        return installed;
    }

    private List<DeployedStreetlight> createDeployments(int count, int offset,
                                                        List<StreetlightSpecEntity> specs, List<ZoneEntity> streets) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<DeployedStreetlight> lights = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int streetIndex = (offset + i) % streets.size();
            ZoneEntity street = streets.get(streetIndex);
            DeviceStatus status = randomStatus(random);
            lights.add(new DeployedStreetlight(0, street.getId(),
                    latitudeCenter(street, streetIndex) + jitter(random),
                    longitudeCenter(street, streetIndex) + jitter(random),
                    status, status.getBrightnessPercent(), specs.get(random.nextInt(specs.size()))));
        }
        return lights;
    }

    private List<StreetlightInsertRow> toInsertRows(List<DeployedStreetlight> lights) {
        return lights.stream()
                .map(light -> new StreetlightInsertRow(light.getSharedStreetlight().getSpecId(), light.getZoneId(),
                        light.getLatitude(), light.getLongitude(), light.getStatus(), light.getBrightnessPercent()))
                .toList();
    }

    private DeviceStatus randomStatus(ThreadLocalRandom random) {
        int roll = random.nextInt(PERCENT_BOUND);
        if (roll < ON_UPPER_PERCENT) {
            return DeviceStatus.ON;
        }
        if (roll < DIM_UPPER_PERCENT) {
            return DeviceStatus.DIM;
        }
        return roll < OFF_UPPER_PERCENT ? DeviceStatus.OFF : DeviceStatus.FAULTY;
    }

    private double latitudeCenter(ZoneEntity street, int index) {
        return street.getLatitude() != null
                ? street.getLatitude()
                : BASE_LATITUDE + (index / STREETS_PER_ROW) * STREET_SPACING_DEGREES;
    }

    private double longitudeCenter(ZoneEntity street, int index) {
        return street.getLongitude() != null
                ? street.getLongitude()
                : BASE_LONGITUDE + (index % STREETS_PER_ROW) * STREET_SPACING_DEGREES;
    }

    private double jitter(ThreadLocalRandom random) {
        return random.nextDouble(-STREET_JITTER_DEGREES, STREET_JITTER_DEGREES);
    }


    public void changeStatus(Long lightId, String statusName) throws ResourceNotFoundException, ValidationException {
        DeviceStatus status = requireStatus(statusName);
        if (lightId == null || lightDAO.updateStatus(lightId, status, status.getBrightnessPercent()) == 0) {
            throw new ResourceNotFoundException("Street light not found.");
        }
    }

    public int changeStreetStatus(Long zoneId, String statusName) throws ResourceNotFoundException, ValidationException {
        DeviceStatus status = requireStatus(statusName);
        if (status == DeviceStatus.FAULTY) {
            throw new ValidationException(List.of("Use On, Dimmed or Off for a whole street."));
        }
        ZoneEntity street = zoneId == null ? null
                : zoneDAO.findById(zoneId).filter(zone -> zone.getZoneType() == ZoneType.STREET).orElse(null);
        if (street == null) {
            throw new ResourceNotFoundException("Street not found.");
        }
        return lightDAO.updateStatusByZone(street.getId(), status, status.getBrightnessPercent());
    }


    public MemoryComparison compareMemory(int count) throws ValidationException {
        requireOption(count, AppConstants.MEMORY_TEST_OPTIONS);
        List<StreetlightSpecEntity> specs = specDAO.findAll();
        if (specs.isEmpty()) {
            throw new ValidationException(List.of("No lamp types available."));
        }
        return benchmark.compare(count, specs);
    }


    private void requireOption(int value, List<Integer> allowed) throws ValidationException {
        if (!allowed.contains(value)) {
            throw new ValidationException(List.of("Choose one of the listed sizes."));
        }
    }

    private DeviceStatus requireStatus(String name) throws ValidationException {
        DeviceStatus status = parseStatus(name);
        if (status == null) {
            throw new ValidationException(List.of("Select a valid status."));
        }
        return status;
    }

    private DeviceStatus parseStatus(String name) {
        try {
            return name == null || name.isBlank() ? null : DeviceStatus.valueOf(name.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}