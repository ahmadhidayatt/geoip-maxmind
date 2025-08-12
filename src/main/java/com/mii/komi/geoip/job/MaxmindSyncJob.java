package com.mii.komi.geoip.job;

import com.maxmind.geoip2.DatabaseReader;
import com.mii.komi.geoip.service.LocationDetailsService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
public class MaxmindSyncJob implements Job {

    @Value("${maxmind.update.url}")
    private String mmdbUrl;

    @Value("${komi.mii.geoip.mmdb.path}")
    private String mmdbPath;

    @Value("${komi.mii.geoip.mmdb.backup-dir:./data/backups}")
    private String backupDir;

    @Autowired
    private LocationDetailsService locationDetailsService;

    @SneakyThrows
    @Override
    public void execute(JobExecutionContext context) {
        log.info("Starting MaxMind MMDB sync job...");
        locationDetailsService.closeDatabaseReader();
        Thread.sleep(200);
        try {
            // 1. Download .tar.gz ke file sementara
            Path tempTarGz = Files.createTempFile("GeoLite2-", ".tar.gz");
            log.info("Downloading MMDB archive from {}", mmdbUrl);

            try (InputStream in = new URL(mmdbUrl).openStream()) {
                Files.copy(in, tempTarGz, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Backup file tar.gz berdasarkan timestamp
            Files.createDirectories(Path.of(backupDir));
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            Path backupTarGz = Path.of(backupDir, "GeoLite2-City-" + timestamp + ".tar.gz");
            Files.copy(tempTarGz, backupTarGz);

            // 3. Extract GeoLite2-City.mmdb dari tar.gz ke file sementara
            Path extractedMmdbTemp = Files.createTempFile("GeoLite2-City-", ".mmdb");

            try (InputStream fi = Files.newInputStream(tempTarGz);
                 BufferedInputStream bi = new BufferedInputStream(fi);
                 GzipCompressorInputStream gzi = new GzipCompressorInputStream(bi);
                 TarArchiveInputStream tarInput = new TarArchiveInputStream(gzi)) {

                TarArchiveEntry entry;
                boolean found = false;
                while ((entry = tarInput.getNextTarEntry()) != null) {
                    String name = entry.getName();
                    if (!entry.isDirectory() && name.endsWith("GeoLite2-City.mmdb")) {
                        log.info("Extracting file from archive: {}", name);
                        try (OutputStream out = Files.newOutputStream(extractedMmdbTemp)) {
                            byte[] buffer = new byte[8192];
                            int n;
                            while ((n = tarInput.read(buffer)) != -1) {
                                out.write(buffer, 0, n);
                            }
                        }
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    throw new IOException("GeoLite2-City.mmdb not found in archive");
                }
            }

            // 4. Replace file mmdb lama dengan file baru (atomic)
            Path targetPath = Path.of(mmdbPath);

            if (Files.exists(targetPath)) {
                try {
                    Files.delete(targetPath);
                } catch (Exception ex) {
                    log.warn("Failed to delete old mmdb file, skipping delete: {}", ex.getMessage());
                }
            }

            Files.move(extractedMmdbTemp, targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            // Reload dbReader
            locationDetailsService.reloadDatabaseReader();
            log.info("MaxMind MMDB updated successfully at {}", targetPath.toAbsolutePath());


        } catch (Exception e) {
            log.error("Failed to sync MMDB:", e);
        }
    }
}
