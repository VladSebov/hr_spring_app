package ru.ystu.hr_spring_app.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.ystu.hr_spring_app.entity.User;
import ru.ystu.hr_spring_app.exception.UserNotFoundException;
import ru.ystu.hr_spring_app.exception.UserValidationException;
import ru.ystu.hr_spring_app.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new UserValidationException("Username already exists: " + user.getUsername());
        }

        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));

        return userRepository.save(user);
    }

    public User update(Long id, User updatedUser) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));

        if (userRepository.findByUsername(updatedUser.getUsername()).isPresent()
                && !user.getUsername().equals(updatedUser.getUsername())) {
            throw new UserValidationException("Username already exists: " + updatedUser.getUsername());
        }

        updatedUser.setPasswordHash(passwordEncoder.encode(updatedUser.getPasswordHash()));
        updatedUser.setId(id);

        return userRepository.save(updatedUser);
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }
}
