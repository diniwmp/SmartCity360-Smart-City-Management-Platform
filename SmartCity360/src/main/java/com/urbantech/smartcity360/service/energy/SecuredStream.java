package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class SecuredStream {
    private final List<SecurityLayer> layers;
    private final String payloadBase64;
    private final String description;
    private final int originalSize;
    private final int securedSize;
}