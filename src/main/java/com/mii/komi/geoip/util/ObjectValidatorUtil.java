package com.mii.komi.geoip.util;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Set;

@Component
public class ObjectValidatorUtil {
    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    public Set<ConstraintViolation<Object>> validateObject(Object request) {
        Set<ConstraintViolation<Object>> violations;
        violations = validator.validate(request);
        return violations;
    }

    public boolean isDateValidISO(String date) {
        return dateValidator(date, DateTimeFormatter.ISO_DATE_TIME);
    }

    public boolean isDateValidCustom(String date, String pattern) {
        return dateValidator(date, DateTimeFormatter.ofPattern(pattern));
    }

    private boolean dateValidator(String date, DateTimeFormatter dtf) {
        try {
            dtf.parse(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}