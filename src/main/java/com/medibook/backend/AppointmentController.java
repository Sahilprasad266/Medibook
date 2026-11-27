package com.medibook.backend;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

    // Book an appointment: the server gives the next token number
    @PostMapping("/appointments")
    public ResponseEntity<?> book(@RequestBody Appointment req) {
        if (req.getDate() == null || req.getDate().isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body("Pick today or a future date");
        }
        if (req.getDoctorId() == null || !doctorRepo.existsById(req.getDoctorId())) {
            return ResponseEntity.status(404).body("Doctor not found");
        }
        int token = repo.findByDoctorIdAndDate(req.getDoctorId(), req.getDate()).size() + 1;
        req.setToken(token);
        req.setStatus("Booked");
        return ResponseEntity.status(201).body(repo.save(req));
    }

    // List one patient's appointments
    @GetMapping("/appointments")
    public List<Appointment> mine(@RequestParam(name = "patientName") String patientName) {
        return repo.findByPatientName(patientName);
    }

    // Cancel an appointment
    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable("id") Long id) {
        Optional<Appointment> found = repo.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Appointment a = found.get();
        a.setStatus("Cancelled");
        return ResponseEntity.ok(repo.save(a));
    }

    // Live queue for a doctor (today)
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

    // Demo: mark the next patient as done so the queue moves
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