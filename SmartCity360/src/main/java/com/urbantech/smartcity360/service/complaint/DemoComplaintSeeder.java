package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.dao.ComplaintDAO;
import com.urbantech.smartcity360.dao.UserDAO;
import com.urbantech.smartcity360.dao.ZoneDAO;
import com.urbantech.smartcity360.dto.ComplaintForm;
import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.exception.ActionNotAllowedException;
import com.urbantech.smartcity360.exception.ResourceNotFoundException;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.ComplaintEntity;
import com.urbantech.smartcity360.model.ZoneEntity;
import com.urbantech.smartcity360.model.enums.ComplaintCategory;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.model.enums.ZoneType;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DemoComplaintSeeder {

    private static final Logger LOG = Logger.getLogger(DemoComplaintSeeder.class.getName());
    private static final String RESIDENT = "resident";
    private static final String STAFF = "staff";
    private static final String SUPERVISOR = "supervisor";

    private final ComplaintDAO complaintDAO;
    private final UserDAO userDAO;
    private final ZoneDAO zoneDAO;
    private final ComplaintManagementService service;

    public DemoComplaintSeeder() {
        this(new ComplaintDAO(), new UserDAO(), new ZoneDAO(), new ComplaintManagementService());
    }

    public DemoComplaintSeeder(ComplaintDAO complaintDAO, UserDAO userDAO, ZoneDAO zoneDAO,
                               ComplaintManagementService service) {
        this.complaintDAO = complaintDAO;
        this.userDAO = userDAO;
        this.zoneDAO = zoneDAO;
        this.service = service;
    }

    public void seedIfEmpty() {
        if (complaintDAO.count() > 0) {
            LOG.info("Complaints already exist, skipping seeding.");
            return;
        }
        Optional<LoggedInUser> resident = userOf(RESIDENT);
        Optional<LoggedInUser> staff = userOf(STAFF);
        Optional<LoggedInUser> supervisor = userOf(SUPERVISOR);
        if (resident.isEmpty() || staff.isEmpty() || supervisor.isEmpty()) {
            LOG.info("Demo users not found, skipping complaint seeding.");
            return;
        }

        Map<String, ZoneEntity> zones = Stream.concat(
                        zoneDAO.findByType(ZoneType.STREET).stream(), zoneDAO.findByType(ZoneType.BUILDING).stream())
                .collect(Collectors.toMap(ZoneEntity::getCode, Function.identity()));

        try {
            ComplaintEntity lamp = service.submit(form("Street light flickering at night",
                    "The street light near the bus halt keeps flickering and goes off after midnight.",
                    ComplaintCategory.STREETLIGHT, SeverityLevel.LOW, zones.get("STR-FORT-01")), resident.get());
            service.startWork(lamp.getId(), staff.get());
            service.resolve(lamp.getId(), staff.get(), "Faulty bulb replaced and tested for two nights.");

            ComplaintEntity garbage = service.submit(form("Garbage not collected for a week",
                    "The bins on this road have not been emptied and the smell is spreading to nearby houses.",
                    ComplaintCategory.WASTE, SeverityLevel.MEDIUM, zones.get("STR-BOR-02")), resident.get());
            service.escalate(garbage.getId(), supervisor.get(),
                    "Needs a special collection vehicle that is beyond the supervisor budget.");

            service.submit(form("Exposed live wires near the school",
                    "Electric wires are hanging low outside the school gate. Children walk here every day.",
                    ComplaintCategory.ELECTRICITY, SeverityLevel.HIGH, zones.get("BLD-B02")), resident.get());

            service.submit(form("Transformer sparking beside the hospital",
                    "A transformer next to the hospital wing is sparking and there is a burning smell.",
                    ComplaintCategory.ELECTRICITY, SeverityLevel.CRITICAL, zones.get("BLD-B01")), resident.get());

            service.submit(form("Loud music late at night",
                    "A shop is playing loud music until 2 AM almost every day.",
                    ComplaintCategory.NOISE, SeverityLevel.LOW, zones.get("STR-FORT-02")), resident.get());

            ComplaintEntity pothole = service.submit(form("Large pothole on the main road",
                    "A deep pothole is damaging vehicles and causing traffic to slow down.",
                    ComplaintCategory.ROAD, SeverityLevel.MEDIUM, zones.get("STR-BOR-01")), resident.get());
            service.startWork(pothole.getId(), supervisor.get());

            LOG.info("Demo complaints seeded (6).");
        } catch (ValidationException | ResourceNotFoundException | ActionNotAllowedException e) {
            LOG.log(Level.SEVERE, "Demo complaint seeding failed", e);
        }
    }

    private Optional<LoggedInUser> userOf(String username) {
        return userDAO.findByUsername(username).map(LoggedInUser::from);
    }

    private ComplaintForm form(String title, String description, ComplaintCategory category,
                               SeverityLevel severity, ZoneEntity zone) {
        ComplaintForm form = new ComplaintForm();
        form.setTitle(title);
        form.setDescription(description);
        form.setCategory(category.name());
        form.setSeverity(severity.name());
        form.setZoneId(zone == null ? "" : String.valueOf(zone.getId()));
        return form;
    }
}