package com.mii.komi.geoip.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends Exception {
    private final HttpStatus httpCode;

    // System Header

    private final String headerMessage;
    private final ServiceCode ServiceCode;
    // BI-FAST Spec

    private final String responseMessage;



    public enum ServiceCode {
        LOCATION_DETAILS("101");

        private final String value;

        ServiceCode(String value) {
            this.value = value;
        }

        public String value() {
            return this.value;
        }
    }


}
