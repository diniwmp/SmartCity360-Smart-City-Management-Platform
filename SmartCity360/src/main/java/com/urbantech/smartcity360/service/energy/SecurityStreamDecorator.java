// DECORATOR: Decorator (abstract)
package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;

public abstract class SecurityStreamDecorator implements MeterDataStream {

    //  HAS-A relationship
    protected final MeterDataStream wrapped;

    private byte[] cachedData;

    protected SecurityStreamDecorator(MeterDataStream wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public final byte[] getData() {
        if (cachedData == null) {
            cachedData = transform(wrapped.getData());
        }
        return cachedData.clone();
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + " + layer().getLabel();
    }

    protected abstract byte[] transform(byte[] input);

    protected abstract SecurityLayer layer();
}