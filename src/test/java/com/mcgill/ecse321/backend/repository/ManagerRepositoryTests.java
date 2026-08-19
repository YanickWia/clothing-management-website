package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Manager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test class for ManagerRepository.
 *
 * This class tests basic CRUD operations (Create, Read, Delete)
 * for the Manager entity using Spring Data JPA.
 */
@SpringBootTest
public class ManagerRepositoryTests {

    @Autowired
    private ManagerRepository managerRepository;

    /**
     * Clean up the database after each test to avoid side effects.
     */
    @AfterEach
    public void tearDown() {
        managerRepository.deleteAll();
    }

    /**
     * Test that a Manager can be persisted and then retrieved by ID.
     */
    @Test
    public void testPersistAndLoadManager() {
        // Create a new Manager
        Manager manager = new Manager();
        manager.setEmail("someone@gmail.com");
        manager.setName("Someone Someone");
        manager.setPassword("aBadPassword$24");

        // Save the manager to the database
        manager = managerRepository.save(manager);
        int managerId = manager.getId();

        // Retrieve the manager from the database
        Manager loadedManager = managerRepository.findById(managerId).orElse(null);

        // Verify that the manager exists and has the correct ID
        assert loadedManager != null;
        assert loadedManager.getId() == managerId;
    }

    /**
     * Test that a Manager can be persisted and all attributes are correctly saved and loaded.
     */
    @Test
    public void testPersistAndLoadManagerWithAttributes() {
        // Create a new Manager with attributes
        Manager manager = new Manager();
        manager.setEmail("someone@gmail.com");
        manager.setName("Someone Someone");
        manager.setPassword("aBadPassword$24");

        // Save the manager to the database
        manager = managerRepository.save(manager);
        int managerId = manager.getId();

        // Retrieve the manager from the database
        Manager loadedManager = managerRepository.findById(managerId).orElse(null);

        // Verify that all attributes are correctly persisted
        assert loadedManager != null;
        assert loadedManager.getEmail().equals("someone@gmail.com");
        assert loadedManager.getName().equals("Someone Someone");
        assert loadedManager.getPassword().equals("aBadPassword$24");
    }

    /**
     * Test that a Manager can be deleted from the repository.
     */
    @Test
    public void testDeleteManager() {
        // Create and save a new Manager
        Manager manager = new Manager();
        manager.setEmail("someone@gmail.com");
        manager.setName("Someone Someone");
        manager.setPassword("aBadPassword$24");

        manager = managerRepository.save(manager);
        int managerId = manager.getId();

        // Delete the manager by ID
        managerRepository.deleteById(managerId);

        // Verify that the manager no longer exists in the repository
        assert managerRepository.findById(managerId).isEmpty();
    }
}
