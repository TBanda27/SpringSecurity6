package com.springsecurity.controller;

import com.springsecurity.dto.UserRequestDTO;
import com.springsecurity.dto.UserResponseDTO;
import com.springsecurity.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Slf4j
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody UserRequestDTO userRequestDTO) {
        log.info("UserController:createUser {}", userRequestDTO);
        return new ResponseEntity<>(userService.createUser(userRequestDTO), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        log.info("UserController:getUser by id {}", id);
        return new ResponseEntity<>(userService.findUserById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        log.info("UserController:getAllUsers");
        // This method would require an additional service method to fetch all users
        // Assuming userService has a method getAllUsers() that returns List<UserResponseDTO>
        return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
    }
}
