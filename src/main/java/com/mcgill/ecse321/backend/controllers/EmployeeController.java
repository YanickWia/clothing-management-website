package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.AccountRequestDto;
import com.mcgill.ecse321.backend.dto.response.EmployeeDto;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.services.EmployeeService;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

  @Autowired
  private EmployeeService employeeService;

  @Autowired
  private AuthorizationService authorizationService;

  @PostMapping
  public ResponseEntity<EmployeeDto> createEmployee(@RequestParam int requesterId,
                                                    @Valid @RequestBody AccountRequestDto request) {
    authorizationService.requireManager(requesterId);
    Employee employee = employeeService.createEmployee(
        request.getEmail(), request.getPassword(), request.getName());
    return new ResponseEntity<>(convertToDto(employee), HttpStatus.CREATED);
  }

  @GetMapping("/{id}")
  public ResponseEntity<EmployeeDto> getEmployee(@RequestParam int requesterId, @PathVariable int id) {
    if (requesterId == id) {
      authorizationService.requireEmployeeForId(requesterId, id);
    } else {
      authorizationService.requireManager(requesterId);
    }
    Employee employee = employeeService.getEmployeeById(id);
    return ResponseEntity.ok(convertToDto(employee));
  }

  @GetMapping
  public ResponseEntity<List<EmployeeDto>> getAllEmployees(@RequestParam int requesterId) {
    authorizationService.requireManager(requesterId);
    List<EmployeeDto> employees = employeeService.getAllEmployees()
        .stream()
        .map(this::convertToDto)
        .collect(Collectors.toList());
    return ResponseEntity.ok(employees);
  }

  @PutMapping("/{id}")
  public ResponseEntity<EmployeeDto> updateEmployee(@RequestParam int requesterId,
                                                    @PathVariable int id,
                                                    @Valid @RequestBody AccountRequestDto request) {
    if (requesterId == id) {
      authorizationService.requireEmployeeForId(requesterId, id);
    } else {
      authorizationService.requireManager(requesterId);
    }
    Employee employee = employeeService.updateEmployee(
        id, request.getEmail(), request.getName(), request.getPassword());
    return ResponseEntity.ok(convertToDto(employee));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteEmployee(@RequestParam int requesterId, @PathVariable int id) {
    authorizationService.requireManager(requesterId);
    employeeService.deleteEmployee(id);
    return ResponseEntity.noContent().build();
  }

  private EmployeeDto convertToDto(Employee employee) {
    return new EmployeeDto(employee.getId(), employee.getEmail(), employee.getName());
  }
}