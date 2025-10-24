package com.take.loadbalance.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OnAppStart {


    @Value("${spring.profiles.active}")
    private String profileActive;

    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_GREEN = "\u001B[32m";

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() throws Exception {

        System.out.println("\n\n\n\n");
        System.out.println("-------------- Spring Boot Application Started! --------------");
        System.out.println("----------------- Profile Active: " + ANSI_GREEN + profileActive + ANSI_RESET + " -----------------");
        System.out.println("\n\n");

    }

}
