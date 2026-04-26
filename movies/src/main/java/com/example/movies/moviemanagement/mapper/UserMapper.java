package com.example.movies.moviemanagement.mapper;
import org.springframework.stereotype.Component;

import com.example.movies.moviemanagement.dto.UserDTO;
import com.example.movies.moviemanagement.entity.User;


@Component
public class UserMapper {
    public UserDTO toDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail());
    }

    public User toEntity(UserDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        return user;
    }
}
