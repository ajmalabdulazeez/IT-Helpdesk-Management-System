package com.example.helpdesk.service;


import com.example.helpdesk.repository.AdminUserRepository;
import com.example.helpdesk.model.AdminUser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private AdminUserRepository adminUserRepository;

    public boolean login(String username, String password) {
        Optional<AdminUser> user = adminUserRepository.findByUsername(username);
        return user.isPresent() && user.get().getPassword().equals(password);
    }
}