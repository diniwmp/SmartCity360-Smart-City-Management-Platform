package com.urbantech.smartcity360.service.lighting;

import com.urbantech.smartcity360.dao.StreetlightDAO;
import com.urbantech.smartcity360.dao.StreetlightSpecDAO;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.StreetlightSpecEntity;
import com.urbantech.smartcity360.util.AppConstants;

import java.util.logging.Level;
import java.util.logging.Logger;

public class DemoStreetlightSeeder {

    private static final Logger LOG = Logger.getLogger(DemoStreetlightSeeder.class.getName());

    private final StreetlightSpecDAO specDAO;
    private final StreetlightDAO lightDAO;
    private final LightingGridService service;

    public DemoStreetlightSeeder() {
        this(new StreetlightSpecDAO(), new StreetlightDAO(), new LightingGridService());
    }

    public DemoStreetlightSeeder(StreetlightSpecDAO specDAO, StreetlightDAO lightDAO, LightingGridService service) {
        this.specDAO = specDAO;
        this.lightDAO = lightDAO;
        this.service = service;
    }

    public void seedIfEmpty() {
        if (specDAO.count() == 0) {
            specDAO.save(spec("LED-30", "UrbanBeam LED 30", 30, "LED", 4000, 50_000));
            specDAO.save(spec("LED-60", "UrbanBeam LED 60", 60, "LED", 4000, 50_000));
            specDAO.save(spec("LED-100", "HighBay LED 100", 100, "LED", 5000, 60_000));
            specDAO.save(spec("NA-150", "Classic Sodium 150", 150, "SODIUM", 2200, 24_000));
            LOG.info("Street light specifications seeded (4).");
        }
        if (lightDAO.count() > 0) {
            LOG.info("Street lights already exist, skipping seeding.");
            return;
        }
        try {
            int installed = service.installLights(AppConstants.DEMO_LIGHT_COUNT);
            LOG.info("Demo street lights seeded (" + installed + ").");
        } catch (ValidationException e) {
            LOG.log(Level.WARNING, "Street light seeding skipped: {0}", e.getMessage());
        }
    }

    private StreetlightSpecEntity spec(String code, String model, int wattage, String bulb, int colorK, int lifespan) {
        StreetlightSpecEntity spec = new StreetlightSpecEntity();
        spec.setSpecCode(code);
        spec.setModelName(model);
        spec.setWattage(wattage);
        spec.setBulbType(bulb);
        spec.setColorTemperatureK(colorK);
        spec.setLifespanHours(lifespan);
        return spec;
    }
}