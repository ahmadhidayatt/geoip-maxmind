package com.mii.komi.geoip.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.ObjectWriter;


import com.mii.komi.geoip.exception.BusinessException;
import com.mii.komi.geoip.util.ObjectValidatorUtil;
import javax.validation.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;



import java.io.IOException;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class PayloadValidationService {
    @Autowired
    private ObjectValidatorUtil objectValidatorUtil;
    private ObjectWriter objectWriter = new ObjectMapper().writer();
    private ObjectReader objectReader = new ObjectMapper().reader();

    public <T> Boolean doValidate(Object payload, Class<T> targetClass) throws BusinessException {
        Set<ConstraintViolation<Object>> violations = null;
        try {
            String payloadJsonString = this.objectWriter.writeValueAsString(payload);
            T payloadObject = this.objectReader.readValue(payloadJsonString, targetClass);
            violations = this.objectValidatorUtil.validateObject(payloadObject);
        } catch (IOException e) {
            log.error("Failed to validate payload, with error {}", e.getMessage());
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    e.getMessage(),
                    BusinessException.ServiceCode.LOCATION_DETAILS,
                    HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        }

        // check if there is a constraint
        if (!violations.isEmpty()) {
            StringBuffer respMsgBuff = new StringBuffer();
            AtomicInteger n = new AtomicInteger();
            int size = violations.size();
            violations.forEach(c -> {
                if (n.get() < size - 1) {
                    respMsgBuff.append(c.getPropertyPath() + " " + c.getMessage() + ", ");
                } else {
                    respMsgBuff.append(c.getPropertyPath() + " " + c.getMessage());
                }
                n.getAndIncrement();
            });

            // substring to max according to BI-FAST
            if (respMsgBuff.length() > 150) {
                respMsgBuff.substring(0, 150);
            }

            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    respMsgBuff.toString(),
                    BusinessException.ServiceCode.LOCATION_DETAILS,
                    HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        }
        return true;

    }
}
