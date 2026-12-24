package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.exception.StreamProcessingException;
import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.service.energy.StreamInspection.StageInfo;
import com.urbantech.smartcity360.service.energy.StreamInspection.Step;
import com.urbantech.smartcity360.util.CompressionUtil;
import com.urbantech.smartcity360.util.CryptoUtil;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class StreamPayloadDecoder {

    private static final int PREVIEW_LENGTH = 44;

    public StreamInspection inspect(Long readingId, String meterCode, String layersApplied, String payloadBase64) {
        List<SecurityLayer> applied = SecurityLayer.parseList(layersApplied);

        byte[] received;
        try {
            received = Base64.getDecoder().decode(payloadBase64 == null ? "" : payloadBase64);
        } catch (IllegalArgumentException e) {
            return failure(readingId, meterCode, applied, new byte[0],
                    List.of(new Step("Stored payload is not valid Base64", false)), "The stored stream is corrupted.");
        }

        List<byte[]> snapshots = new ArrayList<>();
        snapshots.add(received);
        List<Step> steps = new ArrayList<>();
        byte[] current = received;

        for (int i = applied.size() - 1; i >= 0; i--) {
            SecurityLayer layer = applied.get(i);
            try {
                current = reverse(layer, current, meterCode);
                steps.add(new Step(layer.getVerifyLabel() + " (" + layer.getAlgorithm() + ")", true));
                snapshots.add(current);
            } catch (StreamProcessingException e) {
                steps.add(new Step(layer.getLabel() + " check failed: " + e.getMessage(), false));
                return failure(readingId, meterCode, applied, received, steps,
                        "Verification FAILED. This reading must not be trusted.");
            }
        }

        String message = applied.isEmpty()
                ? "No security layer was applied, so nothing can detect if this reading was changed."
                : "All checks passed. The receiver recovered the original reading.";
        return new StreamInspection(readingId, meterCode, applied, buildStages(applied, snapshots), steps,
                true, new String(current, StandardCharsets.UTF_8), message);
    }

    private byte[] reverse(SecurityLayer layer, byte[] data, String meterCode) {
        return switch (layer) {
            case AUTHENTICATION -> CryptoUtil.verifyAndStrip(meterCode, data);
            case ENCRYPTION -> CryptoUtil.decrypt(data);
            case COMPRESSION -> CompressionUtil.gunzip(data);
        };
    }

    private List<StageInfo> buildStages(List<SecurityLayer> applied, List<byte[]> snapshots) {
        List<StageInfo> stages = new ArrayList<>();
        int layerCount = applied.size();
        for (int k = 0; k <= layerCount; k++) {
            byte[] data = snapshots.get(layerCount - k);
            if (k == 0) {
                stages.add(new StageInfo("Raw reading", data.length, new String(data, StandardCharsets.UTF_8)));
            } else {
                SecurityLayer layer = applied.get(k - 1);
                stages.add(new StageInfo("+ " + layer.getLabel(), data.length, base64Preview(data)));
            }
        }
        return stages;
    }

    private StreamInspection failure(Long readingId, String meterCode, List<SecurityLayer> applied,
                                     byte[] received, List<Step> steps, String message) {
        List<StageInfo> stages = List.of(new StageInfo("Received stream", received.length, base64Preview(received)));
        return new StreamInspection(readingId, meterCode, applied, stages, steps, false, null, message);
    }

    private String base64Preview(byte[] data) {
        String encoded = Base64.getEncoder().encodeToString(data);
        return encoded.length() <= PREVIEW_LENGTH ? encoded : encoded.substring(0, PREVIEW_LENGTH) + "...";
    }
}