package com.take.loadbalance.config;

import com.take.loadbalance.dto.login.LdapDTO;
import com.take.loadbalance.service.MsUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OnAppStart {

    private final MsUserService msUserService;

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

        // LdapDTO user = new LdapDTO();
        // user.setUsername("dev");
        // user.setPassword("81dc9bdb52d04dc20036dbd8313ed055");
        // user.setEmail("dev@123");
        // user.setFirstName("dev 1");
        // user.setLastName("local");
        // user.setFullName("dev 1 local");
        // user.setCompany("takeIt");
        // msUserService.createUserByLdap(user);

    }

}
