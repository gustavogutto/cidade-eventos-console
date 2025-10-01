package com.cidadeeventos.service;

import com.cidadeeventos.model.User;

public class UserService {
    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
