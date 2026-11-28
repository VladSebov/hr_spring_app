package ru.ystu.hr_spring_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ystu.hr_spring_app.entity.Employee;

public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

}
