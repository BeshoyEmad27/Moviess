package com.example.movies.moviemanagement.dto;
import com.example.movies.moviemanagement.entity.User;

public class UserDTO {
    private Long id;
    private String username;
    private String email;

    public UserDTO() {
    }

    public UserDTO(Long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public static UserDTO fromEntity(User entity) {
        return new UserDTO(entity.getId(), entity.getUsername(), entity.getEmail());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}