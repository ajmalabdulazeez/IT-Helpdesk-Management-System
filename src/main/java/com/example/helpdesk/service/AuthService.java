package com.example.helpdesk.service;

import com.example.helpdesk.model.AdminUser;
import com.example.helpdesk.model.AuthSession;
import com.example.helpdesk.model.LoginResponse;
import com.example.helpdesk.repository.AdminUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

    @Service
    public class AuthService {

        @Autowired
        private AdminUserRepository adminUserRepository;

        private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        private final Map<String, AuthSession> sessions = new ConcurrentHashMap<>();

        public LoginResponse login(String username, String password) {
            AdminUser user = adminUserRepository.findByUsername(username).orElse(null);

            if (user == null || !passwordMatches(user, password)) {
                return null;
            }

            String token = UUID.randomUUID().toString();
            sessions.put(token, new AuthSession(user.getUsername(), user.getRole(),
                    user.getEmployeeId(), user.getTechnicianId()));

            return new LoginResponse(token, user.getUsername(), user.getRole(),
                    user.getEmployeeId(), user.getTechnicianId());
        }

        private boolean passwordMatches(AdminUser user, String rawPassword) {
            String stored = user.getPassword();
            if (stored == null || rawPassword == null) return false;

            if (stored.startsWith("$2")) {
                return encoder.matches(rawPassword, stored);
            }

            if (stored.equals(rawPassword)) {
                user.setPassword(encoder.encode(rawPassword));
                adminUserRepository.save(user);
                return true;
            }
            return false;
        }

        public AuthSession getSession(String token) {
            return token == null ? null : sessions.get(token);
        }

        public void logout(String token) {
            sessions.remove(token);
        }


        public void createAccount(String username, String rawPassword, String role,
                                  Long employeeId, Long technicianId) {
            if (adminUserRepository.findByUsername(username).isPresent()) return;

            AdminUser user = new AdminUser();
            user.setUsername(username);
            user.setPassword(encoder.encode(rawPassword));
            user.setRole(role);
            user.setEmployeeId(employeeId);
            user.setTechnicianId(technicianId);
            adminUserRepository.save(user);
        }
        @Transactional
        public void deleteEmployeeAccount(Long employeeId) {
            adminUserRepository.deleteByEmployeeId(employeeId);
        }

        @Transactional
        public void deleteTechnicianAccount(Long technicianId) {
            adminUserRepository.deleteByTechnicianId(technicianId);
        }
    }

