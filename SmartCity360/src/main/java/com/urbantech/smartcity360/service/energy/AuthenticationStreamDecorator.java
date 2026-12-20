// Decorator: ConcreteDecorator 3

package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.util.CryptoUtil;

public class AuthenticationStreamDecorator extends SecurityStreamDecorator {

    private final String meterCode;

    public AuthenticationStreamDecorator(MeterDataStream wrapped, String meterCode) {
        super(wrapped);
        this.meterCode = meterCode;
    }

    @Override
    protected byte[] transform(byte[] input) {
        return CryptoUtil.sign(meterCode, input);
    }

    @Override
    protected SecurityLayer layer() {
        return SecurityLayer.AUTHENTICATION;
    }
}