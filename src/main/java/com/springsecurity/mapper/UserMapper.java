package com.springsecurity.mapper;

import com.springsecurity.dto.UserResponseDTO;
import com.springsecurity.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponseDTO userToUserResponseDTO(User user){
        return  new UserResponseDTO(user.getId(),user.getUsername(),user.getEmail(), user.getRolesAsStringSet());
    }
}
