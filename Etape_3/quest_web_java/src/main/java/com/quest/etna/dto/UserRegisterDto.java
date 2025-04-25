package com.quest.etna.dto;

import com.quest.etna.model.UserRole;
import com.quest.etna.model.User;

public class UserRegisterDto {
    private int id;
    private String username;
    private UserRole role;

    public UserRegisterDto() {}

    public UserRegisterDto(int id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public UserRegisterDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.role = user.getRole();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
