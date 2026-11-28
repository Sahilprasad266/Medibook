package com.medibook.backend;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/symptoms")
public class SymptomController {

    public record SymptomRequest(String symptoms) {}

    private final SymptomService service;

    public SymptomController(SymptomService service) {
        this.service = service;
    }

    @PostMapping("/check")
    public Map<String, Object> check(@RequestBody SymptomRequest req) {
        return service.check(req.symptoms());
    }
}