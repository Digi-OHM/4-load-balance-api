package com.take.loadbalance.dto.login;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JwtResponse {
    String accessToken;
    String refreshToken;
}