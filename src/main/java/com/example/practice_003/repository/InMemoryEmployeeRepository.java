package com.example.practice_003.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.practice_003.model.Employee;

@Repository
public class InMemoryEmployeeRepository implements EmployeeRepository {

    private final AtomicLong sequence = new AtomicLong(0);
    private final Map<Long, Employee> store = new LinkedHashMap<>();

    public InMemoryEmployeeRepository() {
        save(new Employee(
                null,
                "mẫu",
                "Nhân viên",
                12.0,
                java.time.LocalDate.of(2024, 5, 20),
                "nguyenvana@example.com"
        ));
    }

    @Override
    public synchronized List<Employee> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized Optional<Employee> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized Employee save(Employee employee) {
        if (employee.getId() == null) {
            employee.setId(sequence.incrementAndGet());
        }

        store.put(employee.getId(), copy(employee));
        return employee;
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    private static Employee copy(Employee e) {
        return new Employee(
                e.getId(),
                e.getFullName(),
                e.getPosition(),
                e.getSalary(),
                e.getHireDate(),
                e.getEmail()
        );
    }
}