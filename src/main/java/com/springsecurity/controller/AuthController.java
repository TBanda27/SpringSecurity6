package com.springsecurity.controller;

import com.springsecurity.dto.LoginRequestDTO;
import com.springsecurity.entity.User;
import com.springsecurity.util.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public void login(@RequestBody LoginRequestDTO loginRequestDTO, HttpServletResponse response) throws IOException {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDTO.username(),
                        loginRequestDTO.password()
                )
        );
        User user = (User) authentication.getPrincipal();
        String token = jwtUtil.generateToken(user);
        log.info("Login successful - User: {} | Token: {}", user.getUsername(), token);

        // Return token as JSON response
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"message\":\"Login successful\",\"token\":\"%s\",\"type\":\"Bearer\",\"expiresIn\":120,\"username\":\"%s\",\"email\":\"%s\"}",
                token,
                user.getUsername(),
                user.getEmail()
        ));
        response.getWriter().flush();
    }
}
