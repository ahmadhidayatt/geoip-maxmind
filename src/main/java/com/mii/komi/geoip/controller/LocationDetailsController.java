package com.mii.komi.geoip.controller;
import com.mii.komi.geoip.constant.ResourceURL;
import com.mii.komi.geoip.dto.LocationDetailsRequest;
import com.mii.komi.geoip.dto.LocationDetailsResponse;
import com.mii.komi.geoip.service.LocationDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping(ResourceURL.V1_GEOIP)
public class LocationDetailsController {

    @Autowired
    private  LocationDetailsService locationDetailsService;

    @PostMapping(value = ResourceURL.LOCATION_DETAILS)
    public ResponseEntity<LocationDetailsResponse> transferCredit(@RequestBody LocationDetailsRequest request) throws IOException {
        return locationDetailsService.sendRequest(request);
    }
}
