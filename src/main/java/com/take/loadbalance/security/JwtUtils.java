package com.take.loadbalance.security;

import com.take.loadbalance.dto.login.DecodeJwt;
import com.take.loadbalance.dto.login.JwtResponse;
import com.take.loadbalance.entity.MsUserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtUtils {
    @Value("${JwtAccessExpirationMs}")
    private long JwtAccessExpirationMs;

    @Value("${JwtRefreshExpirationMs}")
    private long JwtRefreshExpirationMs;

    @Value("${jwtAccessSecret}")
    private String jwtAccessSecret;

    @Value("${jwtRefreshSecret}")
    private String jwtRefreshSecret;

//    private final RoleUserRepository roleUserRepository;

    // ===================== Secret Keys =====================
    private SecretKey getAccessSignInKey() {
        byte[] bytes = Decoders.BASE64.decode(jwtAccessSecret);
        return Keys.hmacShaKeyFor(bytes);
    }

    private SecretKey getRefreshSignInKey() {
        byte[] bytes = Decoders.BASE64.decode(jwtRefreshSecret);
        return Keys.hmacShaKeyFor(bytes);
    }

    public JwtResponse generateJwtToken(Authentication authentication, MsUserEntity userEntity) {
        if (authentication.getPrincipal() instanceof UserDetailsImpl userDetails) {
            List<String> roleCodes = List.of("ADMIN", "DEV");
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", userEntity.getId());
            claims.put("userCode", userEntity.getUserCode());
            claims.put("username", userEntity.getUsername());
            claims.put("email", userEntity.getEmail());
            claims.put("firstName", userEntity.getFirstName());
            claims.put("lastName", userEntity.getLastName());
            claims.put("roles", roleCodes);

            // Access Token อายุสั้น (เช่น 15 นาที)
            String accessToken = Jwts.builder()
                    .setClaims(claims)
                    .setSubject(userDetails.getUsername())
                    .claim("token_type", "access")
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + JwtAccessExpirationMs))
                    .signWith(getAccessSignInKey(), SignatureAlgorithm.HS256)
                    .compact();

            // Refresh Token อายุยาว (เช่น 7 วัน)
            String refreshToken = Jwts.builder()
                    .setSubject(userDetails.getUsername())
                    .claim("token_type", "refresh")
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + JwtRefreshExpirationMs))
                    .signWith(getRefreshSignInKey(), SignatureAlgorithm.HS256)
                    .compact();

            return JwtResponse.builder().accessToken(accessToken).refreshToken(refreshToken).build();
        }
        return null;
    }

    public JwtResponse generateRefreshJwtToken(MsUserEntity userEntity) {
        List<String> roleCodes = List.of("ADMIN", "DEV"); // หรือดึงจาก DB
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userEntity.getId());
        claims.put("userCode", userEntity.getUserCode());
        claims.put("username", userEntity.getUsername());
        claims.put("email", userEntity.getEmail());
        claims.put("firstName", userEntity.getFirstName());
        claims.put("lastName", userEntity.getLastName());
        claims.put("roles", roleCodes);

        // Access Token
        String accessToken = Jwts.builder()
                .setClaims(claims)
                .setSubject(userEntity.getUsername())
                .claim("token_type", "access")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JwtAccessExpirationMs))
                .signWith(getAccessSignInKey(), SignatureAlgorithm.HS256)
                .compact();

        // Refresh Token
        String refreshToken = Jwts.builder()
                .setSubject(userEntity.getUsername())
                .claim("token_type", "refresh")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JwtRefreshExpirationMs))
                .signWith(getRefreshSignInKey(), SignatureAlgorithm.HS256)
                .compact();

        return JwtResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public Map<String, Object> getClaims(Authentication auth) {
        Map<String, Object> claims = new HashMap<>();
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        claims.put("email", ((UserDetailsImpl) userDetails).getEmail());
        claims.put("role", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));
        return claims;
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getAccessSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractSubject(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public DecodeJwt decodeJwt(HttpServletRequest jwtRequest) {
        try {
            String headerAuth = jwtRequest.getHeader("Authorization");
            if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
                String jwt = headerAuth.substring(7);

                Claims claims = Jwts.parser()
                        .setSigningKey(getAccessSignInKey())
                        .build()
                        .parseClaimsJws(jwt)
                        .getBody();

                List<String> rolesList = (List<String>) claims.get("roles");
                String[] rolesArray = rolesList.toArray(new String[0]);

                DecodeJwt decodedJwt = DecodeJwt.builder()
                        .id(claims.get("id", Long.class))
                        .profileCode(claims.get("profileCode", String.class))
                        .firstName(claims.get("firstName", String.class))
                        .lastName(claims.get("lastName", String.class))
                        .roles(rolesArray)
                        .email(claims.getSubject())
                        .iat(claims.getIssuedAt().toString())
                        .exp(claims.getExpiration().toString())
                        .build();

                return decodedJwt;
            }
            return null;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT token", e);
        }
    }

    public boolean validateJwtToken(String token) {
        try {
            extractAllClaims(token); // ถ้า parse ผ่าน แปลว่า token ถูกต้อง
            return true;
        } catch (Exception e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    // ตรวจสอบว่าเป็น refresh token และยังไม่หมดอายุ
    public boolean validateRefreshToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(getRefreshSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String type = claims.get("token_type", String.class);
            if (!"refresh".equals(type)) {
                log.warn("Token is not a refresh token");
                return false;
            }

            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            log.error("Invalid refresh token: {}", e.getMessage());
            return false;
        }
    }

    public String extractRefreshSubject(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(getRefreshSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (Exception e) {
            log.error("Cannot extract subject from refresh token: {}", e.getMessage());
            return null;
        }
    }

    public long getJwtRefreshExpirationMs() {
        return JwtRefreshExpirationMs;
    }

}