package ru.ystu.hr_spring_app.exception;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(Long id) {
        super("Employee with id: " + id + " not found");
    }
}
