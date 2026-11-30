package com.example.helpdesk.service;

import com.example.helpdesk.model.User;
import com.example.helpdesk.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final String DEFAULT_PASSWORD = "welcome123";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    public List<User> getAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return userRepository.findAll();
        }
        return userRepository.findByFullNameContainingIgnoreCase(keyword);
    }

    public User add(User user) {
        User saved = userRepository.save(user);
        authService.createAccount(saved.getEmail(), DEFAULT_PASSWORD,
                "EMPLOYEE", saved.getUserId(), null);
        return saved;
    }

    public User update(Long id, User newData) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return null;

        user.setFullName(newData.getFullName());
        user.setEmail(newData.getEmail());
        user.setDepartment(newData.getDepartment());
        user.setPhone(newData.getPhone());
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        authService.deleteEmployeeAccount(id);
        userRepository.deleteById(id);
    }
}