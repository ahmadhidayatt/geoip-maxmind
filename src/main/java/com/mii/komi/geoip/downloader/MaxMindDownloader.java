package com.mii.komi.geoip.downloader;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class MaxMindDownloader {

    @Value("${komi.mii.geoip.mmdb.path}")
    private String dbPath;

    @Value("${maxmind.license:}")
    private String licenseKey;

    private final WebClient webClient = WebClient.builder().build();

    // runs once at startup + weekly
    @Scheduled(initialDelay = 10000, fixedDelay = 60_000)
    public void downloadWeekly() {
        if (licenseKey == null || licenseKey.isBlank()) {
            System.out.println("No MaxMind license key configured, skipping download.");
            return;
        }

        try {
            String url = "https://download.maxmind.com/app/geoip_download"
                    + "?edition_id=GeoLite2-City"
                    + "&license_key=" + licenseKey
                    + "&suffix=tar.gz";

            byte[] data = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();

            Path tmp = Files.createTempDirectory("geoip-tmp");
            Path tgz = tmp.resolve("db.tar.gz");
            Files.write(tgz, data);

            File dest = Path.of(dbPath).toFile();
            dest.getParentFile().mkdirs();

            Process p = new ProcessBuilder("/bin/sh", "-c",
                    "tar -xzf " + tgz.toAbsolutePath()
                            + " -O --wildcards --no-anchored '*.mmdb' > "
                            + dest.getAbsolutePath()
            ).inheritIO().start();

            int rc = p.waitFor();
            if (rc == 0) {
                System.out.println("Downloaded and extracted GeoLite2-City.mmdb to: " + dest.getAbsolutePath());
            } else {
                System.err.println("Failed to extract mmdb, rc=" + rc);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
