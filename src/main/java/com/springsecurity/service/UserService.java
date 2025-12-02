package com.springsecurity.service;

import com.springsecurity.dto.UserRequestDTO;
import com.springsecurity.dto.UserResponseDTO;
import com.springsecurity.entity.User;
import com.springsecurity.enums.Role;
import com.springsecurity.mapper.UserMapper;
import com.springsecurity.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@Slf4j
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final UserMapper userMapper;

    public UserService( UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.userMapper = userMapper;
    }

    public UserResponseDTO createUser(UserRequestDTO userRequestDTO) {
        log.info("UserController:createUser {}", userRequestDTO);
        if(!Objects.equals(userRequestDTO.password(), userRequestDTO.verifyPassword())){
            throw new IllegalArgumentException("Passwords don't match");
        }
        User user = User.builder()
                .email(userRequestDTO.email())
                .username(userRequestDTO.username())
                .password(bCryptPasswordEncoder.encode(userRequestDTO.password()))
                .roles(Set.of(Role.ROLE_USER))
                .build();

        userRepository.saveAndFlush(user);
        return  userMapper.userToUserResponseDTO(user);
    }

    public UserResponseDTO findUserById(Long id) {
        log.info("UserController:findUserById {}", id);
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return  userMapper.userToUserResponseDTO(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find by email first (for login), then fallback to username
        return userRepository.findByEmail(username)
                .or(() -> userRepository.findByUsername(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public List<UserResponseDTO> getAllUsers() {
        log.info("UserService:getAllUsers");
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(userMapper::userToUserResponseDTO)
                .toList();
    }
}
