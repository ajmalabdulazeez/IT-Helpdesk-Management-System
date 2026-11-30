package com.example.helpdesk.repository;

import com.example.helpdesk.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByFullNameContainingIgnoreCase(String keyword);
}