// Decorator: ConcreteDecorator 2

package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.util.CryptoUtil;

public class EncryptionStreamDecorator extends SecurityStreamDecorator {

    public EncryptionStreamDecorator(MeterDataStream wrapped) {
        super(wrapped);
    }

    @Override
    protected byte[] transform(byte[] input) {
        return CryptoUtil.encrypt(input);
    }

    @Override
    protected SecurityLayer layer() {
        return SecurityLayer.ENCRYPTION;
    }
}