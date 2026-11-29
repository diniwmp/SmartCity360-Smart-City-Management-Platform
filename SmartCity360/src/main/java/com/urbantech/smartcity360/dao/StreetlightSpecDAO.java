package com.urbantech.smartcity360.dao;

import com.urbantech.smartcity360.model.StreetlightSpecEntity;

import java.util.HashMap;
import java.util.Map;

public class StreetlightSpecDAO extends BaseDAO<StreetlightSpecEntity> {

    public StreetlightSpecDAO() {
        super(StreetlightSpecEntity.class);
    }

    public Map<Long, Long> usageCounts() {
        return read(session -> {
            Map<Long, Long> usage = new HashMap<>();
            session.createQuery("select l.spec.id, count(l) from StreetlightEntity l group by l.spec.id", Object[].class)
                    .getResultList()
                    .forEach(row -> usage.put((Long) row[0], (Long) row[1]));
            return usage;
        });
    }
}