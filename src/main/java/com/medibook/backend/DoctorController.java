package com.medibook.backend;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository repo;

    public DoctorController(DoctorRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Doctor> all(
            @RequestParam(name = "specialization", required = false) String specialization) {
        if (specialization == null || specialization.isBlank()) {
            return repo.findAll();
        }
        return repo.findBySpecialization(specialization);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> one(@PathVariable("id") Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}