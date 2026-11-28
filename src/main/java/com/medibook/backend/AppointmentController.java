package com.medibook.backend;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @PostMapping("/appointments")
    public ResponseEntity<Appointment> book(@RequestBody Appointment req, HttpServletRequest http) {
        Appointment saved = service.book(
                (Long) http.getAttribute("userId"),
                (String) http.getAttribute("userName"), req);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping("/appointments")
    public List<Appointment> mine(HttpServletRequest http) {
        return service.mine((Long) http.getAttribute("userId"));
    }

    @PutMapping("/appointments/{id}/cancel")
    public Appointment cancel(@PathVariable("id") Long id, HttpServletRequest http) {
        return service.cancel(id, (Long) http.getAttribute("userId"));
    }

    @GetMapping("/queue/{doctorId}")
    public Map<String, Object> queue(@PathVariable("doctorId") Long doctorId) {
        return service.queue(doctorId);
    }

    @PutMapping("/queue/{doctorId}/next")
    public Appointment next(@PathVariable("doctorId") Long doctorId) {
        return service.next(doctorId);
    }
}