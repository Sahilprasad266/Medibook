package com.medibook.backend;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentRepository repo;
    private final DoctorRepository doctorRepo;

    public AppointmentController(AppointmentRepository repo, DoctorRepository doctorRepo) {
        this.repo = repo;
        this.doctorRepo = doctorRepo;
    }

    // Book: the logged-in user comes from the token, not from the request body
    @PostMapping("/appointments")
    public ResponseEntity<?> book(@RequestBody Appointment req, HttpServletRequest http) {
        if (req.getDate() == null || req.getDate().isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body("Pick today or a future date");
        }
        if (req.getDoctorId() == null || !doctorRepo.existsById(req.getDoctorId())) {
            return ResponseEntity.status(404).body("Doctor not found");
        }
        req.setUserId((Long) http.getAttribute("userId"));
        req.setPatientName((String) http.getAttribute("userName"));
        int token = repo.findByDoctorIdAndDate(req.getDoctorId(), req.getDate()).size() + 1;
        req.setToken(token);
        req.setStatus("Booked");
        return ResponseEntity.status(201).body(repo.save(req));
    }

    // Only the logged-in user's own appointments
    @GetMapping("/appointments")
    public List<Appointment> mine(HttpServletRequest http) {
        return repo.findByUserId((Long) http.getAttribute("userId"));
    }

    // Cancel: only the owner can cancel
    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable("id") Long id, HttpServletRequest http) {
        Optional<Appointment> found = repo.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Appointment a = found.get();
        if (!Objects.equals(a.getUserId(), http.getAttribute("userId"))) {
            return ResponseEntity.status(403).body("This is not your appointment");
        }
        a.setStatus("Cancelled");
        return ResponseEntity.ok(repo.save(a));
    }

    // Live queue for a doctor (today), public
    @GetMapping("/queue/{doctorId}")
    public ResponseEntity<?> queue(@PathVariable("doctorId") Long doctorId) {
        Optional<Doctor> doc = doctorRepo.findById(doctorId);
        if (doc.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<Appointment> waiting = repo.findByDoctorIdAndDateAndStatusOrderByTokenAsc(
                doctorId, LocalDate.now(), "Booked");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("doctor", doc.get().getName());
        result.put("nowServing", waiting.isEmpty() ? null : waiting.get(0).getToken());
        result.put("waiting", waiting.size());
        result.put("estimatedWaitMinutes", waiting.size() * doc.get().getAvgMinutes());
        return ResponseEntity.ok(result);
    }

    // Demo only: mark the next patient as done
    @PutMapping("/queue/{doctorId}/next")
    public ResponseEntity<?> next(@PathVariable("doctorId") Long doctorId) {
        List<Appointment> waiting = repo.findByDoctorIdAndDateAndStatusOrderByTokenAsc(
                doctorId, LocalDate.now(), "Booked");
        if (waiting.isEmpty()) {
            return ResponseEntity.badRequest().body("Nobody is waiting");
        }
        Appointment a = waiting.get(0);
        a.setStatus("Completed");
        return ResponseEntity.ok(repo.save(a));
    }
}