package com.springsecurity.handler;

import com.springsecurity.entity.User;
import com.springsecurity.enums.Role;
import com.springsecurity.repository.UserRepository;
import com.springsecurity.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {

        // Extract email from OAuth2User
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // Find or create user in database
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    log.info("New OAuth2 user detected. Creating user with email: {}", email);
                    User newUser = User.builder()
                            .email(email)
                            .username(name != null ? name : email.split("@")[0])
                            .password("") // OAuth2 users don't have password
                            .roles(Set.of(Role.ROLE_USER))
                            .build();
                    return userRepository.save(newUser);
                });
        String token = jwtUtil.generateToken(user);
        log.info("User: {}", user.getUsername());
        log.info("Email: {}", user.getEmail());
        log.info("Token: {}", token);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"message\":\"OAuth2 login successful\",\"token\":\"%s\",\"type\":\"Bearer\",\"expiresIn\":120,\"username\":\"%s\",\"email\":\"%s\"}",
                token,
                user.getUsername(),
                user.getEmail()
        ));
        response.getWriter().flush();
    }
}
