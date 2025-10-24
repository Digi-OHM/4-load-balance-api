package com.take.loadbalance.controller;

import java.net.InetAddress;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProcessController {

    @GetMapping("/api/process")
    public ResponseEntity<String> process() {
        String hostname;
        try {
            hostname = InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            hostname = "unknown-host";
        }

        long timeMillis = System.currentTimeMillis();
        String timeStr = Instant.ofEpochMilli(timeMillis)
                                .atZone(ZoneId.systemDefault())
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        System.out.println("👉 Request received on " + hostname + " at " + timeStr);

        return ResponseEntity.ok("Handled by " + hostname + " at " + timeStr);
    }
}
