package com.mii.komi.geoip.util;

import org.springframework.http.HttpStatus;

public class ResponseCodeUtil {
    public static String constructResponseCode(HttpStatus httpCode, String serviceCode){
        return httpCode.value() + serviceCode ;
    }
}
