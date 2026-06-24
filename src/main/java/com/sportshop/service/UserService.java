package com.sportshop.service;

import com.sportshop.model.User;
import com.sportshop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public User register(String fullName, String email, String password, String phone) {
        if (userRepository.existsByEmail(email)) throw new RuntimeException("Email đã tồn tại!");
        return userRepository.save(User.builder()
            .fullName(fullName).email(email)
            .password(passwordEncoder.encode(password))
            .phone(phone).role(User.Role.USER).build());
    }

    public Optional<User> findByEmail(String email) { return userRepository.findByEmail(email); }
    public User save(User user) { return userRepository.save(user); }
}
