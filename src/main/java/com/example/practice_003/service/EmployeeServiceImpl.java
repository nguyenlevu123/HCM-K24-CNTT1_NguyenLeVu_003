package com.example.practice_003.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.practice_003.model.Employee;
import com.example.practice_003.model.EmployeeForm;
import com.example.practice_003.repository.EmployeeRepository;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Employee> findAll(String keyword, String sortField, String sortDir) {
        List<Employee> filtered = applySearch(repository.findAll(), keyword);
        return applySort(filtered, sortField, sortDir);
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Employee create(EmployeeForm form) {
        Employee employee = new Employee(
                null,
                form.getFullName(),
                form.getPosition(),
                form.getSalary(),
                form.getHireDate(),
                form.getEmail()
        );
        return repository.save(employee);
    }

    @Override
    public Employee update(EmployeeForm form) {
        Employee employee = new Employee(
                form.getId(),
                form.getFullName(),
                form.getPosition(),
                form.getSalary(),
                form.getHireDate(),
                form.getEmail()
        );
        return repository.save(employee);
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }

    private static List<Employee> applySearch(List<Employee> input, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return input;
        }

        String q = keyword.trim().toLowerCase(Locale.ROOT);

        return input.stream()
                .filter(e -> containsIgnoreCase(e.getFullName(), q)
                        || containsIgnoreCase(e.getPosition(), q))
                .collect(Collectors.toList());
    }

    private static boolean containsIgnoreCase(String value, String keywordLower) {
        if (!StringUtils.hasText(value)) {
            return false;
        }

        return value.toLowerCase(Locale.ROOT).contains(keywordLower);
    }

    private static List<Employee> applySort(List<Employee> input, String sortField, String sortDir) {
        Comparator<Employee> comparator = comparatorFor(sortField);
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        if (desc) {
            comparator = comparator.reversed();
        }

        return input.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private static Comparator<Employee> comparatorFor(String sortField) {
        String field = sortField == null ? "" : sortField.trim();

        return switch (field) {
            case "salary" -> Comparator.comparing(Employee::getSalary, nullsLastNatural());
            case "hireDate" -> Comparator.comparing(Employee::getHireDate, nullsLastNatural());
            case "fullName" -> Comparator.comparing(e -> safeLower(e.getFullName()));
            default -> Comparator.comparing(Employee::getId, nullsLastNatural());
        };
    }

    private static String safeLower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    private static <T extends Comparable<T>> Comparator<T> nullsLastNatural() {
        return Comparator.nullsLast(Comparator.naturalOrder());
    }
}