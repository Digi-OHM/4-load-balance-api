package com.take.loadbalance.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class FilterSecurityConfig extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;
    private final List<String> refreshTokenAllowedPaths;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // if (request instanceof HttpServletRequest httpRequest) {
        //     String origin = httpRequest.getHeader("Origin");
        //     String method = httpRequest.getMethod();
        //     String path = httpRequest.getRequestURI();
        //     log.info("CORS request: origin={}, method={}, path={}", origin, method, path);
        // }
        
        String jwt = parseJwt(request);
        if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
            Claims claims = jwtUtils.extractAllClaims(jwt);
            String tokenType = (String) claims.get("token_type");
            String requestURI = request.getRequestURI();

            // ใช้ AntPathMatcher ตรวจ whitelist
            AntPathMatcher matcher = new AntPathMatcher();
            boolean isRefreshAllowed = refreshTokenAllowedPaths.stream()
                    .anyMatch(path -> matcher.match(path, requestURI));

            if ("refresh".equals(tokenType) && !isRefreshAllowed) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Refresh token cannot access this API");
                return;
            }

            String username = jwtUtils.extractSubject(jwt);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }
}
