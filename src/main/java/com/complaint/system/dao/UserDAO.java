package com.complaint.system.dao;

import com.complaint.system.model.User;

public interface UserDAO {
    User findByEmail(String email);
    boolean save(User user);
    boolean registerUser(User user);
    User loginUser(String email, String password);
    User loginUser(String email, String password, String role);
    User loginUser(User user);
}