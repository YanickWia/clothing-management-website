package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Employee;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test class for EmployeeRepository.
 *
 * This class verifies basic CRUD operations (Create, Read, Delete)
 * for the Employee entity using Spring Data JPA.
 */
@SpringBootTest
public class EmployeeRepositoryTests {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Clean up the database after each test to avoid side effects.
     */
    @AfterEach
    public void tearDown() {
        employeeRepository.deleteAll();
    }

    /**
     * Test that an Employee can be persisted and retrieved by ID.
     */
    @Test
    public void testPersistAndLoadEmployee() {
        // Create a new Employee
        Employee employee = new Employee();
        employee.setEmail("someone@gmail.com");
        employee.setName("Someone Someone");
        employee.setPassword("aBadPassword$24");

        // Save the employee to the database
        employee = employeeRepository.save(employee);
        int employeeId = employee.getId();

        // Retrieve the employee from the database
        Employee loadedEmployee = employeeRepository.findById(employeeId).orElse(null);

        // Verify that the employee exists and has the correct ID
        assert loadedEmployee != null;
        assert loadedEmployee.getId() == employeeId;
    }

    /**
     * Test that an Employee can be persisted and all attributes are correctly saved and loaded.
     */
    @Test
    public void testPersistAndLoadEmployeeWithAttributes() {
        // Create a new Employee with attributes
        Employee employee = new Employee();
        employee.setEmail("someone@gmail.com");
        employee.setName("Someone Someone");
        employee.setPassword("aBadPassword$24");

        // Save the employee to the database
        employee = employeeRepository.save(employee);
        int employeeId = employee.getId();

        // Retrieve the employee from the database
        Employee loadedEmployee = employeeRepository.findById(employeeId).orElse(null);

        // Verify that all attributes are correctly persisted
        assert loadedEmployee != null;
        assert loadedEmployee.getEmail().equals("someone@gmail.com");
        assert loadedEmployee.getName().equals("Someone Someone");
        assert loadedEmployee.getPassword().equals("aBadPassword$24");
    }

    /**
     * Test that an Employee can be deleted from the repository.
     */
    @Test
    public void testDeleteEmployee() {
        // Create and save a new Employee
        Employee employee = new Employee();
        employee.setEmail("someone@gmail.com");
        employee.setName("Someone Someone");
        employee.setPassword("aBadPassword$24");

        employee = employeeRepository.save(employee);
        int employeeId = employee.getId();

        // Delete the employee by ID
        employeeRepository.deleteById(employeeId);

        // Verify that the employee no longer exists in the repository
        assert employeeRepository.findById(employeeId).isEmpty();
    }
}