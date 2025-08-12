package com.mii.komi.geoip.constant;

public enum ServiceCode {
    ACCESS_TOKEN("073"),
    LOCATION_DETAILS("101");

    private final String value;

    private ServiceCode(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }
}
