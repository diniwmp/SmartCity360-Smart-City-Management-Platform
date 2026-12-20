// Decorator: ConcreteDecorator 1
package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.util.CompressionUtil;


public class CompressionStreamDecorator extends SecurityStreamDecorator {

    public CompressionStreamDecorator(MeterDataStream wrapped) {
        super(wrapped);
    }

    @Override
    protected byte[] transform(byte[] input) {
        return CompressionUtil.gzip(input);
    }

    @Override
    protected SecurityLayer layer() {
        return SecurityLayer.COMPRESSION;
    }
}