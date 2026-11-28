package ru.ystu.hr_spring_app.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ystu.hr_spring_app.entity.User;

import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
