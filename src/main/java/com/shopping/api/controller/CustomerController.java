package com.shopping.api.controller;

import com.shopping.api.model.Customer;
import com.shopping.api.repository.CustomerRepository;
import com.shopping.api.exception.ErrorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerRepository repo;

    @GetMapping
    public ResponseEntity<?> getAll() {
        try {
            return ResponseEntity.ok(repo.getAll());
        } catch (SQLException e) {
            return ResponseEntity.status(500)
                    .body(new ErrorResponse(500, "Database error: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        try {
            Customer c = repo.getById(id);
            if (c == null) {
                return ResponseEntity.status(404)
                        .body(new ErrorResponse(404, "Customer not found: " + id));
            }
            return ResponseEntity.ok(c);
        } catch (SQLException e) {
            return ResponseEntity.status(500)
                    .body(new ErrorResponse(500, "Database error"));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Customer c) {
        try {
            if (c.getId() == null || c.getId().trim().isEmpty()) {
                return ResponseEntity.status(400)
                        .body(new ErrorResponse(400, "ID is required"));
            }
            if (repo.exists(c.getId())) {
                return ResponseEntity.status(409)
                        .body(new ErrorResponse(409, "Customer already exists"));
            }
            repo.add(c);
            return ResponseEntity.status(201).body(c);
        } catch (SQLException e) {
            return ResponseEntity.status(500)
                    .body(new ErrorResponse(500, "Failed to create"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Customer c) {
        try {
            if (!repo.exists(id)) {
                return ResponseEntity.status(404)
                        .body(new ErrorResponse(404, "Not found"));
            }
            repo.update(id, c);
            return ResponseEntity.ok(repo.getById(id));
        } catch (SQLException e) {
            return ResponseEntity.status(500)
                    .body(new ErrorResponse(500, "Update failed"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        try {
            if (!repo.exists(id)) {
                return ResponseEntity.status(404)
                        .body(new ErrorResponse(404, "Not found"));
            }
            repo.delete(id);
            return ResponseEntity.ok("{\"message\":\"Deleted\"}");
        } catch (SQLException e) {
            return ResponseEntity.status(500)
                    .body(new ErrorResponse(500, "Delete failed"));
        }
    }
}
