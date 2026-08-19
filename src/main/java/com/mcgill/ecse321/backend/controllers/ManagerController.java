package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.AccountRequestDto;
import com.mcgill.ecse321.backend.dto.response.ManagerDto;
import com.mcgill.ecse321.backend.exception.UnauthorizedException;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.services.ManagerService;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/managers")
public class ManagerController {

  @Autowired
  private ManagerService managerService;

  @Autowired
  private AuthorizationService authorizationService;

  @PostMapping
  public ResponseEntity<ManagerDto> createManager(@RequestParam(required = false) Integer requesterId,
                                                  @Valid @RequestBody AccountRequestDto request) {

    if (managerService.hasAnyManagers()) {
      if (requesterId == null) {
        throw new UnauthorizedException("Requester id is required");
      }
      authorizationService.requireManager(requesterId);
    }

    Manager manager = managerService.createManager(
        request.getEmail(), request.getPassword(), request.getName());
    return new ResponseEntity<>(convertToDto(manager), HttpStatus.CREATED);
  }

  @GetMapping("/exists")
  public ResponseEntity<Boolean> hasAnyManagers() {
    return ResponseEntity.ok(managerService.hasAnyManagers());
  }

  @GetMapping("/{id}")
  public ResponseEntity<ManagerDto> getManager(@RequestParam int requesterId, @PathVariable int id) {
    if (requesterId == id) {
      authorizationService.requireManagerForId(requesterId, id);
    } else {
      authorizationService.requireManager(requesterId);
    }
    Manager manager = managerService.getManagerById(id);
    return ResponseEntity.ok(convertToDto(manager));
  }

  @GetMapping
  public ResponseEntity<List<ManagerDto>> getAllManagers(@RequestParam int requesterId) {
    authorizationService.requireManager(requesterId);
    List<ManagerDto> managers = managerService.getAllManagers()
        .stream()
        .map(this::convertToDto)
        .collect(Collectors.toList());
    return ResponseEntity.ok(managers);
  }

  @PutMapping("/{id}")
  public ResponseEntity<ManagerDto> updateManager(@RequestParam int requesterId,
                                                  @PathVariable int id,
                                                  @Valid @RequestBody AccountRequestDto request) {
    if (requesterId == id) {
      authorizationService.requireManagerForId(requesterId, id);
    } else {
      authorizationService.requireManager(requesterId);
    }
    Manager manager = managerService.updateManager(
        id, request.getEmail(), request.getName(), request.getPassword());
    return ResponseEntity.ok(convertToDto(manager));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteManager(@RequestParam int requesterId, @PathVariable int id) {
    authorizationService.requireManager(requesterId);
    managerService.deleteManager(id);
    return ResponseEntity.noContent().build();
  }

  private ManagerDto convertToDto(Manager manager) {
    return new ManagerDto(manager.getId(), manager.getEmail(), manager.getName());
  }

}