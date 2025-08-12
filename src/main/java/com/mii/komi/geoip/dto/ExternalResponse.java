package com.mii.komi.geoip.dto;

import lombok.Data;

@Data
public class ExternalResponse {
    private String status;
    private String country;
    private String countryCode;
    private String region;
    private String regionName;
    private String city;
    private Double lat;
    private Double lon;
    private String timezone;
    private String isp;
    private String query;
}
