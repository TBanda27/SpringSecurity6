package com.springsecurity.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            // Store login time in session
            session.setAttribute("OAUTH2_LOGIN_TIME", System.currentTimeMillis());
            session.setMaxInactiveInterval(60);
            log.info("OAuth2 login successful. Session created at {} and will expire in 60 seconds.",
                    System.currentTimeMillis());
        }

        super.onAuthenticationSuccess(request, response, authentication);
    }
}
