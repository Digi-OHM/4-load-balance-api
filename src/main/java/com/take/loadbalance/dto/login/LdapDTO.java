package com.take.loadbalance.dto.login;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LdapDTO {
    private String email;
    private String password;
    private String username;
    private String fullName;
    private String firstName;
    private String lastName;
    private String company;
}