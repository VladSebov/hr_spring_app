package ru.ystu.hr_spring_app.service;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import ru.ystu.hr_spring_app.entity.User;
import ru.ystu.hr_spring_app.exception.EmployeeNotFoundException;
import ru.ystu.hr_spring_app.exception.UserNotFoundException;
import ru.ystu.hr_spring_app.exception.UserValidationException;
import ru.ystu.hr_spring_app.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(User user) {
        validateRequired(user);

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new UserValidationException("Username already exists: " + user.getUsername());
        }

        user.setPasswordHash(BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt()));

        return userRepository.save(user);
    }

    public User update(Long id, User updatedUser) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }

        validateRequired(updatedUser);

        if (userRepository.findByUsername(updatedUser.getUsername()).isPresent()) {
            throw new UserValidationException("Username already exists: " + updatedUser.getUsername());
        }

        updatedUser.setPasswordHash(BCrypt.hashpw(updatedUser.getPasswordHash(), BCrypt.gensalt()));

        return userRepository.save(updatedUser);
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    private void validateRequired(User user) {
        if (user.getUsername().isBlank() || user.getPasswordHash().isBlank() || user.getRole().isBlank()) {
            throw new UserValidationException("Not all required fields are filled");
        }
    }

}