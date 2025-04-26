package com.quest.etna.dto;

import com.quest.etna.model.UserRole;
import com.quest.etna.model.User;

public class UserRegisterDto {
    private int id;
    private UserRole role;
    private String username;

    public UserRegisterDto() {
    }

    public UserRegisterDto(int id, UserRole role, String username) {
        this.id = id;
        this.role = role;
        this.username = username;
    }

    public UserRegisterDto(User user) {
        this.id = user.getId();
        this.role = user.getRole();
        this.username = user.getUsername();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
