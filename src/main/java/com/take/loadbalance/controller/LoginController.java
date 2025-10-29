package com.take.loadbalance.controller;

import com.take.loadbalance.dto.login.JwtResponse;
import com.take.loadbalance.entity.MsUserEntity;
import com.take.loadbalance.repository.MsUserRepository;
import com.take.loadbalance.security.JwtUtils;
import com.take.loadbalance.security.UserDetailsImpl;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class LoginController {

    private final AuthenticationConfiguration authConfig;
    private final MsUserRepository msUserRepository;
    private final JwtUtils jwtUtils;

    @Getter
    private static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;
        @NotBlank(message = "Password is required")
        private String password;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest loginMap,
                                             HttpServletResponse response) throws Exception {
        String username = loginMap.getUsername();
        String password = loginMap.getPassword();

        Authentication authentication = authConfig.getAuthenticationManager()
                .authenticate(new UsernamePasswordAuthenticationToken(username, password));

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        MsUserEntity userEntity = msUserRepository.findByUserCode(userDetails.getUserCode());

        JwtResponse jwt = jwtUtils.generateJwtToken(authentication, userEntity);

        return ResponseEntity.ok(JwtResponse.builder()
                .accessToken(jwt.getAccessToken())
                .refreshToken(jwt.getRefreshToken())
                .build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refreshToken(String refreshToken) {
        if (refreshToken != null && jwtUtils.validateRefreshToken(refreshToken)) {
            String username = jwtUtils.extractRefreshSubject(refreshToken);
            MsUserEntity userEntity = msUserRepository.findByUsernameAndIsDelete(username, 0)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            JwtResponse jwt = jwtUtils.generateRefreshJwtToken(userEntity);

            return ResponseEntity.ok(JwtResponse.builder()
                    .accessToken(jwt.getAccessToken())
                    .refreshToken(jwt.getRefreshToken())
                    .build());
        } else {
            return ResponseEntity.status(401).body(null);
        }
    }

    // @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // ตอนนี้ไม่ต้องลบ cookie เพราะไม่ใช้ cookie
        return ResponseEntity.ok().build();
    }
}
