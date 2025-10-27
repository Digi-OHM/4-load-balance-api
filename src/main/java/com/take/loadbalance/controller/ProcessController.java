package com.take.loadbalance.controller;

import java.net.InetAddress;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")  // Base path /api
public class ProcessController {

    private final AtomicInteger callCount = new AtomicInteger(0);

    @GetMapping("/process")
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

        int currentCount = callCount.incrementAndGet();

        System.out.println("👉 Request #" + currentCount + " received on " + hostname + " at " + timeStr);

        return ResponseEntity.ok("Handled by " + hostname + " at " + timeStr + " (Call #" + currentCount + ")");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
