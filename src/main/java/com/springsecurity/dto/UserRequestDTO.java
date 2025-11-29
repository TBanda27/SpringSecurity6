package com.springsecurity.dto;

public record UserRequestDTO(String username, String email, String password, String verifyPassword) {
}
