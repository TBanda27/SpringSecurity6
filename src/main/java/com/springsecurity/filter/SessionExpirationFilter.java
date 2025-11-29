package com.springsecurity.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class SessionExpirationFilter extends OncePerRequestFilter {

    private static final long SESSION_TIMEOUT_MS = 60000; // 60 seconds

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            Long creationTime = (Long) session.getAttribute("OAUTH2_LOGIN_TIME");

            if (creationTime != null) {
                long currentTime = System.currentTimeMillis();
                long sessionAge = currentTime - creationTime;

                if (sessionAge > SESSION_TIMEOUT_MS) {
                    log.info("Session expired after {} ms. Invalidating session.", sessionAge);
                    session.invalidate();
                    response.sendRedirect("/oauth2/authorization/google");
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
