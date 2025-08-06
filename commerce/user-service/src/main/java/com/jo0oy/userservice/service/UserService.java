package com.jo0oy.userservice.service;

import com.jo0oy.userservice.domain.User;
import com.jo0oy.userservice.domain.UserLoginHistory;
import com.jo0oy.userservice.exception.DuplicateUserException;
import com.jo0oy.userservice.exception.UnauthorizedAccessException;
import com.jo0oy.userservice.exception.UserNotFoundException;
import com.jo0oy.userservice.repository.UserLoginHistoryRepository;
import com.jo0oy.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserLoginHistoryRepository userLoginHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       UserLoginHistoryRepository userLoginHistoryRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userLoginHistoryRepository = userLoginHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public User createUser(String email, String password, String name) {
        if(userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateUserException();
        }

        var user = User.builder()
            .email(email)
            .name(name)
            .passwordHash(passwordEncoder.encode(password))
            .build();

        return userRepository.save(user);
    }

    public User authenticate(String email, String password) {
        var user = userRepository.findByEmail(email)
            .orElseThrow(UserNotFoundException::new);


        if(!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedAccessException();
        }

        return user;
    }

    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(UserNotFoundException::new);
    }

    @Transactional
    public User updateUser(Long userId, String name) {
        var user = userRepository.findById(userId)
            .orElseThrow(UserNotFoundException::new);

        user.setName(name);

        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        var user = getUserById(userId);

        if(!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new UnauthorizedAccessException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserLoginHistory> getUserLoginHistory(Long userId) {
        var user = getUserById(userId);

        return userLoginHistoryRepository.findByUserOrderByLoginTimeDesc(user);
    }

}
