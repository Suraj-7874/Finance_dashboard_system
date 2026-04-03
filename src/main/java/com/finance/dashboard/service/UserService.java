package com.finance.dashboard.service;

import com.finance.dashboard.dto.UserRequest;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.exception.ApiException;
import com.finance.dashboard.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User create(UserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
        }
        User u = new User();
        apply(req, u);
        return userRepository.save(u);
    }

    public List<User> list() {
        return userRepository.findAll();
    }

    public User update(Long id, UserRequest req) {
        User user = get(id);
        apply(req, user);
        return userRepository.save(user);
    }

    public User get(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private void apply(UserRequest req, User user) {
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setRole(req.getRole());
        user.setStatus(req.getStatus());
    }
}
