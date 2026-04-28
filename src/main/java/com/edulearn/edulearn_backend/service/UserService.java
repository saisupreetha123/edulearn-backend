package com.edulearn.edulearn_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import com.edulearn.edulearn_backend.model.User;
import com.edulearn.edulearn_backend.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public boolean emailExists(String email) {
        return userRepository.findByEmailIgnoreCase(email).isPresent();
    }

    public User updateUser(Long id, User user) {
        if (userRepository.existsById(id)) {
            user.setId(id);
            return userRepository.save(user);
        }
        return null;
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public User authenticateUser(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(email);
        if (optionalUser.isEmpty()) {
            return null;
        }

        User user = optionalUser.get();
        boolean passwordMatches = passwordEncoder.matches(password, user.getPassword());
        boolean plainPasswordMatches = user.getPassword().equals(password);

        if (passwordMatches || plainPasswordMatches) {
            if (plainPasswordMatches) {
                // Re-hash legacy/plaintext passwords on first successful login
                user.setPassword(passwordEncoder.encode(password));
            }
            user.setLoginCount(user.getLoginCount() + 1);
            return userRepository.save(user);
        }

        return null;
    }
}