package com.example.practice_003.repository;

import java.util.List;
import java.util.Optional;

import com.example.practice_003.model.Employee;

public interface EmployeeRepository {
    List<Employee> findAll();

    Optional<Employee> findById(Long id);

    Employee save(Employee employee);

    boolean deleteById(Long id);

}

