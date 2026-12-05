package com.urbantech.smartcity360.model.enums;

import java.util.Arrays;
import java.util.List;


public enum SecurityLayer {

    COMPRESSION("Compress", "GZIP", "Makes the reading smaller", "Decompressed", "bi-file-zip"),
    ENCRYPTION("Encrypt", "AES-256-GCM", "Keeps the reading private", "Decrypted", "bi-lock"),
    AUTHENTICATION("Sign", "HMAC-SHA256", "Detects if anyone changes the reading", "Signature verified", "bi-patch-check");
    private final String label;
    private final String algorithm;
    private final String description;
    private final String verifyLabel;
    private final String icon;

    SecurityLayer(String label, String algorithm, String description, String verifyLabel, String icon) {
        this.label = label;
        this.algorithm = algorithm;
        this.description = description;
        this.verifyLabel = verifyLabel;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getAlgorithm() { return algorithm; }
    public String getDescription() { return description; }
    public String getVerifyLabel() { return verifyLabel; }
    public String getIcon() { return icon; }

    public static List<SecurityLayer> parseList(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .flatMap(name -> Arrays.stream(values()).filter(layer -> layer.name().equals(name)))
                .toList();
    }
}