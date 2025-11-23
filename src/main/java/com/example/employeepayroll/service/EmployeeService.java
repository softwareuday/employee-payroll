package com.example.employeepayroll.service;

import com.example.employeepayroll.dto.*;
import com.example.employeepayroll.exception.ResourceNotFoundException;
import com.example.employeepayroll.model.Employee;
import com.example.employeepayroll.repository.EmployeeRepository;
import com.example.employeepayroll.util.PayrollCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository repository;

    @Transactional
    public EmployeeResponseDTO create(EmployeeRequestDTO req) {

        if (repository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        Employee emp = Employee.builder()
                .employeeCode(generateCode(req.getName()))
                .name(req.getName())
                .email(req.getEmail())
                .department(req.getDepartment())
                .basicSalary(req.getBasicSalary())
                .build();

        PayrollCalculator.calculate(emp);

        return toDTO(repository.save(emp));
    }

    public EmployeeResponseDTO get(Long id) {
        Employee emp = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        return toDTO(emp);
    }

    @Transactional
    public EmployeeResponseDTO update(Long id, EmployeeRequestDTO req) {
        Employee emp = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (!emp.getEmail().equals(req.getEmail()) && repository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        emp.setName(req.getName());
        emp.setEmail(req.getEmail());
        emp.setDepartment(req.getDepartment());
        emp.setBasicSalary(req.getBasicSalary());

        PayrollCalculator.calculate(emp);

        return toDTO(repository.save(emp));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found");
        }
        repository.deleteById(id);
    }

    public Page<EmployeeResponseDTO> list(int page, int size, String sortBy, String dir) {
        Sort sort = dir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return repository.findAll(pageable).map(this::toDTO);
    }

    public Page<EmployeeResponseDTO> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        return repository.searchByName(name, pageable).map(this::toDTO);
    }

    private String generateCode(String name) {
        String prefix = name.substring(0, Math.min(3, name.length())).toUpperCase();
        String time = String.valueOf(Instant.now().toEpochMilli()).substring(8);
        String unique = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return prefix + "-" + time + "-" + unique;
    }

    private EmployeeResponseDTO toDTO(Employee e) {
        return EmployeeResponseDTO.builder()
                .id(e.getId())
                .employeeCode(e.getEmployeeCode())
                .name(e.getName())
                .email(e.getEmail())
                .department(e.getDepartment())
                .basicSalary(e.getBasicSalary())
                .hra(e.getHra())
                .da(e.getDa())
                .pf(e.getPf())
                .grossSalary(e.getGrossSalary())
                .netSalary(e.getNetSalary())
                .build();
    }
}
