package com.mii.komi.geoip.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import com.maxmind.geoip2.model.CityResponse;
import com.mii.komi.geoip.dto.ExternalResponse;
import com.mii.komi.geoip.dto.LocationDetailsRequest;
import com.mii.komi.geoip.dto.LocationDetailsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import javax.annotation.PostConstruct;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationDetailsService {

    private final ObjectMapper objectMapper;
    private DatabaseReader dbReader;

    @Value("${komi.mii.geoip.mmdb.path}")
    private String mmdbPath;

    @Value("${komi.mii.geoip.external.location-ip-info}")
    private String locationIpInfoEndpoint;

    @PostConstruct
    public void init() throws IOException {
        File database = new File(mmdbPath);
        if (!database.exists()) {
            throw new IOException("GeoLite2-City.mmdb not found at path: " + mmdbPath);
        }
        dbReader = new DatabaseReader.Builder(database).build();
        log.info("MMDB loaded from {}", mmdbPath);
    }

    public ResponseEntity<LocationDetailsResponse> sendRequest(LocationDetailsRequest request) {



        String ip = request.getIp();
        LocationDetailsResponse result = null;
        JsonNode responseJson = null;
        try {
            // 1. Cek dari MMDB lokal
            InetAddress ipAddress = InetAddress.getByName(ip);
            CityResponse cityResponse = dbReader.city(ipAddress);

           // cityResponse =null;
            log.info("📦 Response body: {}", cityResponse);
            if (cityResponse != null && cityResponse.getCountry() != null) {

                result = LocationDetailsResponse.builder()
                        .ip(ip)
                        .country(cityResponse.getCountry().getName())
                        .city(cityResponse.getCity().getName())
                        .latitude(cityResponse.getLocation().getLatitude())
                        .longitude(cityResponse.getLocation().getLongitude())
                        .method("local")
                        .build();

                return ResponseEntity.ok(result);
            }

        } catch (IOException | GeoIp2Exception e) {
            log.warn("Local MMDB lookup failed for IP {}: {}", ip, e.getMessage());
        }
//test
        WebClient webClient = WebClient.builder()
                .filter((drequest, next) -> {
                    log.info("➡️ Request: {} {}", drequest.method(), drequest.url());
                    drequest.headers().forEach((name, values) ->
                            values.forEach(value -> log.debug("Header: {}={}", name, value))
                    );
                    return next.exchange(drequest)
                            .doOnNext(response -> {

                                response.headers().asHttpHeaders().forEach((name, values) ->
                                        values.forEach(value -> log.debug("Header: {}={}", name, value))
                                );
                            });

                })
                .build();

        try {
            String jsonResponse = webClient.get()
                    .uri(locationIpInfoEndpoint + "/" + ip)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(body -> log.info("📦 Response body: {}", body))
                    .block();

            ExternalResponse external = objectMapper.readValue(jsonResponse, ExternalResponse.class);
            result = LocationDetailsResponse.builder()
                    .ip(external.getQuery())
                    .country(external.getCountry())
                    .city(external.getCity())
                    .latitude(external.getLat())
                    .longitude(external.getLon())
                    .method("external")
                    .build();



            return ResponseEntity.ok(result);
//
// 2. Fallback ke API eksternal
//        try {
//            String jsonResponse = WebClient.builder().build()
//                    .get()
//                    .uri(locationIpInfoEndpoint + "/" + ip)
//                    .accept(MediaType.APPLICATION_JSON)
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//
//            result = objectMapper.readValue(jsonResponse, LocationDetailsResponse.class);
//            result.setMethod("external");
//
//            return ResponseEntity.ok(result);

        } catch (JsonProcessingException e) {
            log.error("JSON parse error from external API: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            log.error("External API request failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }
    public void closeDatabaseReader() {
        if (dbReader != null) {
            try {
                dbReader.close();
                dbReader = null;
                log.info("DatabaseReader closed.");
            } catch (IOException e) {
                log.warn("Failed to close DatabaseReader: {}", e.getMessage());
            }
        }
    }

    public void reloadDatabaseReader() throws IOException {
        closeDatabaseReader();
        File database = new File(mmdbPath);
        dbReader = new DatabaseReader.Builder(database).build();
        log.info("MMDB reloaded from {}", mmdbPath);
    }
}
