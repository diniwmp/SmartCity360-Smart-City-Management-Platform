// Decorator: Client
package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Set;


public class EnergyStreamService {

    public SecuredStream secure(String meterCode, double kwh, double voltage,
                                LocalDateTime time, Set<SecurityLayer> requested) {

        MeterDataStream stream = new RawEnergyDataStream(meterCode, kwh, voltage, time);
        int originalSize = stream.getData().length;

        List<SecurityLayer> applied = inCanonicalOrder(requested);
        for (SecurityLayer layer : applied) {
            stream = decorate(stream, layer, meterCode);
        }

        byte[] secured = stream.getData();
        return new SecuredStream(applied, Base64.getEncoder().encodeToString(secured),
                stream.getDescription(), originalSize, secured.length);
    }

    private MeterDataStream decorate(MeterDataStream stream, SecurityLayer layer, String meterCode) {
        return switch (layer) {
            case COMPRESSION -> new CompressionStreamDecorator(stream);
            case ENCRYPTION -> new EncryptionStreamDecorator(stream);
            case AUTHENTICATION -> new AuthenticationStreamDecorator(stream, meterCode);
        };
    }

    private List<SecurityLayer> inCanonicalOrder(Set<SecurityLayer> requested) {
        if (requested == null || requested.isEmpty()) {
            return List.of();
        }
        return Arrays.stream(SecurityLayer.values()).filter(requested::contains).toList();
    }
}