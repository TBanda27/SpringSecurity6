package com.springsecurity.dto;

public record LoginRequestDTO(
        String username,
        String password
) {
}
