package com.aminmessenger.mymessenger.Jwt;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.aminmessenger.mymessenger.Cookie.AuthCookieService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtCookieFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtCookieFilter.class);

    private final JwtService jwtService;
    private final AuthCookieService cookies;

    public JwtCookieFilter(JwtService jwtService, AuthCookieService cookies) {
        this.jwtService = jwtService;
        this.cookies = cookies;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String token = readToken(request);

        if (token == null && "/auth/check".equals(request.getRequestURI())) {
            logger.warn("No authentication cookie received for /auth/check");
        }

        if (token != null) {
            try {
                Claims claims = jwtService.parseToken(token);          // Signatur + Ablauf prüfen
                String role = claims.get("role", String.class);

                var auth = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (JwtException | IllegalArgumentException e) {
                // abgelaufen, gefälscht, kaputt: Cookie gleich entfernen
                response.addHeader("Set-Cookie", cookies.deleteCookie().toString());
                if ("/auth/check".equals(request.getRequestURI())) {
                    logger.warn("JWT rejected for /auth/check: {}", e.getClass().getSimpleName());
                }
            }
        }
        chain.doFilter(request, response);
    }

    private String readToken(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie c : request.getCookies()) {
            if (AuthCookieService.NAME.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
