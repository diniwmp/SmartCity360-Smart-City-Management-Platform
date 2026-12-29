package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.dao.PolicyDAO;
import com.urbantech.smartcity360.dao.UserDAO;
import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.dto.PolicyForm;
import com.urbantech.smartcity360.exception.ResourceNotFoundException;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.PolicyEntity;
import com.urbantech.smartcity360.model.enums.PolicyCategory;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DemoPolicySeeder {

    private static final Logger LOG = Logger.getLogger(DemoPolicySeeder.class.getName());
    private static final String ADMIN_USERNAME = "admin";

    private final PolicyDAO policyDAO;
    private final UserDAO userDAO;
    private final PolicyManagementService service;

    public DemoPolicySeeder() {
        this(new PolicyDAO(), new UserDAO(), new PolicyManagementService());
    }

    public DemoPolicySeeder(PolicyDAO policyDAO, UserDAO userDAO, PolicyManagementService service) {
        this.policyDAO = policyDAO;
        this.userDAO = userDAO;
        this.service = service;
    }

    public void seedIfEmpty() {
        if (policyDAO.count() > 0) {
            LOG.info("Policies already exist, skipping seeding.");
            return;
        }
        Optional<LoggedInUser> admin = userDAO.findByUsername(ADMIN_USERNAME).map(LoggedInUser::from);
        if (admin.isEmpty()) {
            LOG.info("Admin user not found, skipping policy seeding.");
            return;
        }

        try {
            LoggedInUser user = admin.get();
            save("Night-time noise limit", PolicyCategory.NOISE,
                    "NOISE > 70 AND TIME BETWEEN 22:00 AND 06:00", user);
            save("Daytime noise limit", PolicyCategory.NOISE,
                    "NOISE > 85 AND TIME BETWEEN 06:00 AND 22:00", user);
            save("Parking time limit (business hours)", PolicyCategory.PARKING,
                    "PARKED_MINUTES > 120 AND TIME BETWEEN 08:00 AND 18:00", user);
            save("Air quality alert", PolicyCategory.OTHER,
                    "AIR_QUALITY > 150 OR (TEMPERATURE > 38 AND AIR_QUALITY > 100)", user);

            PolicyEntity evening = save("Evening parking restriction", PolicyCategory.PARKING,
                    "PARKED_MINUTES > 30 AND NOT (TIME BETWEEN 08:00 AND 18:00)", user);
            service.setActive(evening.getId(), false);

            LOG.info("Demo policies seeded (5).");
        } catch (ValidationException | ResourceNotFoundException e) {
            LOG.log(Level.SEVERE, "Demo policy seeding failed", e);
        }
    }

    private PolicyEntity save(String name, PolicyCategory category, String rule, LoggedInUser user)
            throws ValidationException {
        PolicyForm form = new PolicyForm();
        form.setName(name);
        form.setCategory(category.name());
        form.setRuleText(rule);
        return service.save(form, user);
    }
}