package com.medibook.backend;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    public record ExplainRequest(String image, String mimeType) {}

    private final PrescriptionService service;

    public PrescriptionController(PrescriptionService service) {
        this.service = service;
    }

    @PostMapping("/explain")
    public Map<String, Object> explain(@RequestBody ExplainRequest req) {
        return service.explain(req.image(), req.mimeType());
    }
}