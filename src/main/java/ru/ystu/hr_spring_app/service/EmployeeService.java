package ru.ystu.hr_spring_app.service;

import org.springframework.stereotype.Service;
import ru.ystu.hr_spring_app.entity.Employee;
import ru.ystu.hr_spring_app.exception.EmployeeIdMismatchException;
import ru.ystu.hr_spring_app.exception.EmployeeNotFoundException;
import ru.ystu.hr_spring_app.repository.EmployeeRepository;

import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public Employee create(Employee employee) {
        employee.setId(null);
        return employeeRepository.save(employee);
    }

    public Employee update(Long id, Employee editedEmployee) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        if (!editedEmployee.getId().equals(id)) {
            throw new EmployeeIdMismatchException(id, editedEmployee.getId());
        }
        return employeeRepository.save(editedEmployee);
    }

    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employeeRepository.deleteById(id);
    }
}
