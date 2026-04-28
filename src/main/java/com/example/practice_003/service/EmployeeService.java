package com.example.practice_003.service;

import java.util.Optional;
import java.util.List;

import com.example.practice_003.model.Employee;
import com.example.practice_003.model.EmployeeForm;

public interface EmployeeService {
    List<Employee> findAll(String keyword, String sortField, String sortDir);

    Optional<Employee> findById(Long id);

    Employee create(EmployeeForm form);

    Employee update(EmployeeForm form);

    boolean deleteById(Long id);

}
