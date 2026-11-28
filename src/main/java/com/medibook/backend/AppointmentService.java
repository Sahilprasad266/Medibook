package com.medibook.backend;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppointmentService {

    private final AppointmentRepository repo;
    private final DoctorRepository doctorRepo;

    public AppointmentService(AppointmentRepository repo, DoctorRepository doctorRepo) {
        this.repo = repo;
        this.doctorRepo = doctorRepo;
    }

    public Appointment book(Long userId, String userName, Appointment req) {
        if (req.getDate() == null || req.getDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick today or a future date");
        }
        if (req.getDoctorId() == null || !doctorRepo.existsById(req.getDoctorId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        req.setUserId(userId);
        req.setPatientName(userName);
        req.setToken(repo.findByDoctorIdAndDate(req.getDoctorId(), req.getDate()).size() + 1);
        req.setStatus("Booked");
        return repo.save(req);
    }

    public List<Appointment> mine(Long userId) {
        return repo.findByUserId(userId);
    }

    public Appointment cancel(Long id, Long userId) {
        Appointment a = repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (!Objects.equals(a.getUserId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your appointment");
        }
        if (!"Booked".equals(a.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only booked appointments can be cancelled");
        }
        a.setStatus("Cancelled");
        return repo.save(a);
    }

    public Map<String, Object> queue(Long doctorId) {
        Doctor doc = doctorRepo.findById(doctorId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        List<Appointment> waiting = repo.findByDoctorIdAndDateAndStatusOrderByTokenAsc(
                doctorId, LocalDate.now(), "Booked");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("doctor", doc.getName());
        result.put("nowServing", waiting.isEmpty() ? null : waiting.get(0).getToken());
        result.put("waiting", waiting.size());
        result.put("estimatedWaitMinutes", waiting.size() * doc.getAvgMinutes());
        return result;
    }

    public Appointment next(Long doctorId) {
        List<Appointment> waiting = repo.findByDoctorIdAndDateAndStatusOrderByTokenAsc(
                doctorId, LocalDate.now(), "Booked");
        if (waiting.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nobody is waiting");
        }
        Appointment a = waiting.get(0);
        a.setStatus("Completed");
        return repo.save(a);
    }
}