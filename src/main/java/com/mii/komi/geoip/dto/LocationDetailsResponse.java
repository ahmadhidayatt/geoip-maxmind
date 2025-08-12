package com.mii.komi.geoip.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationDetailsResponse {
    private String ip;
    private String country;
    private String city;
    private Double latitude;
    private Double longitude;
    private String method;
}
