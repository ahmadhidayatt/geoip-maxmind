package com.mii.komi.geoip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication

public class MiiGeoIpApplication {

	public static void main(String[] args) {
		SpringApplication.run(MiiGeoIpApplication.class, args);
	}

}
