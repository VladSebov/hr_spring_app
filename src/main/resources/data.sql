DELETE FROM employees;
DELETE FROM users;

INSERT INTO employees (last_name, first_name, middle_name, position, department, hire_date)
VALUES ('Иванов','Иван','Иванович','Разработчик','IT-отдел','2021-03-15');

INSERT INTO users (username, password_hash, role)
VALUES ('admin','$2a$10$VqnyZdpk8bQSHV9f/wnEtO7WIfXyMCStj5t3DZS7ItiRUL.qTOIcq','ADMIN');

