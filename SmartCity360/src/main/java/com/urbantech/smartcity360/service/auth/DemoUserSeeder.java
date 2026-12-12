package com.urbantech.smartcity360.service.auth;

import com.urbantech.smartcity360.dao.UserDAO;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.UserRole;

import java.util.logging.Logger;

public class DemoUserSeeder {

    private static final Logger LOG = Logger.getLogger(DemoUserSeeder.class.getName());

    private final UserDAO userDAO;

    public DemoUserSeeder() {
        this(new UserDAO());
    }

    public DemoUserSeeder(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public void seedIfEmpty() {
        if (userDAO.count() > 0) {
            LOG.info("Users already exist, skipping seeding.");
            return;
        }
        userDAO.save(build("System Administrator", "admin", "admin@smartcity360.lk", "0710000001", "admin123", UserRole.ADMIN));
        userDAO.save(build("Nimal Perera", "manager", "manager@smartcity360.lk", "0710000002", "manager123", UserRole.CITY_MANAGER));
        userDAO.save(build("Kamal Silva", "supervisor", "supervisor@smartcity360.lk", "0710000003", "supervisor123", UserRole.SUPERVISOR));
        userDAO.save(build("Sunil Fernando", "staff", "staff@smartcity360.lk", "0710000004", "staff123", UserRole.FIELD_STAFF));
        userDAO.save(build("Amali Jayasinghe", "resident", "resident@smartcity360.lk", "0710000005", "resident123", UserRole.RESIDENT));
        LOG.info("Demo users seeded (5).");
    }

    private User build(String fullName, String username, String email, String phone, String password, UserRole role) {
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(password);
        user.setRole(role);
        return user;
    }
}