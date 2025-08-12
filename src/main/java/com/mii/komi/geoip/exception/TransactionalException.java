package com.mii.komi.geoip.exception;


import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor
public class TransactionalException extends Exception {
    private Category category;
    private HttpStatus httpCode;

    private String responseMessage;

    public enum Category {
        SYSTEM,
        MESSAGE,
        BUSINESS
    }
}
