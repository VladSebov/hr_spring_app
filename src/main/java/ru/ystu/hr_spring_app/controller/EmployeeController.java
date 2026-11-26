package ru.ystu.hr_spring_app.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ystu.hr_spring_app.entity.Employee;
import ru.ystu.hr_spring_app.repository.EmployeeRepository;

import java.util.List;

@RestController
@RequestMapping(path="/api/employees",
        produces="application/json")
@CrossOrigin(origins="localhost:8080")
public class EmployeeController {
    private EmployeeRepository employeeRepo;
    public EmployeeController(EmployeeRepository employeeRepo) {
        this.employeeRepo = employeeRepo;
    }
    @GetMapping()
    public List<Employee> getAllEmployees() {
        return employeeRepo.findAll();
    }
}
