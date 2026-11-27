package ru.ystu.hr_spring_app.exception;

public class EmployeeIdMismatchException extends RuntimeException {

    public EmployeeIdMismatchException(Long pathId, Long bodyId) {
        super("Employee ID in path (" + pathId + ") does not match ID in body: (" + bodyId + ")");
    }
}