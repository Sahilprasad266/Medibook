package com.medibook.backend;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SymptomService {

    private static final List<String> RED_FLAGS = List.of(
            "chest pain", "can't breathe", "cannot breathe", "difficulty breathing",
            "trouble breathing", "unconscious", "fainted", "severe bleeding",
            "stroke", "seizure", "overdose", "poison");
    private static final List<String> CRISIS = List.of(
            "suicide", "kill myself", "end my life", "want to die", "self harm",
            "self-harm", "hurt myself");

    private static final Map<String, String> EMERGENCY = Map.of("name", "Emergency", "number", "112");
    private static final Map<String, String> AMBULANCE = Map.of("name", "Ambulance", "number", "108");
    private static final Map<String, String> TELEMANAS = Map.of("name", "Tele-MANAS", "number", "14416");

    private static final String DISCLAIMER =
            "This is general guidance, not a medical diagnosis. In an emergency call 112.";

    private final GeminiService gemini;
    private final DoctorRepository doctorRepo;

    public SymptomService(GeminiService gemini, DoctorRepository doctorRepo) {
        this.gemini = gemini;
        this.doctorRepo = doctorRepo;
    }

    public Map<String, Object> check(String symptoms) {
        if (symptoms == null || symptoms.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please describe your symptoms");
        }
        String text = symptoms.trim();
        if (text.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please keep it under 500 characters");
        }
        String lower = text.toLowerCase();

        for (String phrase : CRISIS) {
            if (lower.contains(phrase)) {
                return result("emergency", "General Physician",
                        "I am really sorry you are feeling this way. You do not have to go through this alone. "
                                + "Please talk to someone right now: call Tele-MANAS (free, 24x7), or call 112 "
                                + "if you are in immediate danger. If someone you trust is nearby, please tell them how you feel.",
                        List.of(TELEMANAS, EMERGENCY));
            }
        }
        for (String flag : RED_FLAGS) {
            if (lower.contains(flag)) {
                return result("emergency", "General Physician",
                        "These symptoms can be serious. Call 112 or go to the nearest hospital emergency department now.",
                        List.of(EMERGENCY, AMBULANCE));
            }
        }

        List<String> specialties = doctorRepo.findAll().stream()
                .map(Doctor::getSpecialization).distinct().toList();
        String system = """
                You are a symptom triage assistant inside a clinic booking app in India.
                You are not a doctor. Never diagnose and never suggest medicines or doses.
                Reply with EXACTLY these three lines and nothing else:
                URGENCY: one of emergency, soon, routine
                SPECIALTY: exactly one of: %s
                ADVICE: two short sentences of general guidance in simple English, and tell the person to see a doctor.
                If the text is not about health symptoms, reply with URGENCY: routine, SPECIALTY: General Physician, ADVICE: Please describe your symptoms.
                """.formatted(String.join(", ", specialties));

        String raw = gemini.ask(system, "Patient says: " + text);

        String urgency = "routine";
        String specialty = "";
        String advice = "";
        for (String line : raw.split("\\R")) {
            String l = line.trim();
            if (l.regionMatches(true, 0, "URGENCY:", 0, 8)) {
                urgency = l.substring(8).trim().toLowerCase();
            } else if (l.regionMatches(true, 0, "SPECIALTY:", 0, 10)) {
                specialty = l.substring(10).trim();
            } else if (l.regionMatches(true, 0, "ADVICE:", 0, 7)) {
                advice = l.substring(7).trim();
            }
        }

        if (!List.of("emergency", "soon", "routine").contains(urgency)) {
            urgency = "routine";
        }
        final String wanted = specialty;
        String fallback = specialties.contains("General Physician") || specialties.isEmpty()
                ? "General Physician" : specialties.get(0);
        String matched = specialties.stream()
                .filter(s -> s.equalsIgnoreCase(wanted)).findFirst().orElse(fallback);
        if (advice.isBlank()) {
            advice = "Please consult a doctor for a proper check-up.";
        }
        if (advice.length() > 400) {
            advice = advice.substring(0, 400);
        }
        List<Map<String, String>> helplines =
                urgency.equals("emergency") ? List.of(EMERGENCY, AMBULANCE) : List.of();
        return result(urgency, matched, advice, helplines);
    }

    private Map<String, Object> result(String urgency, String specialty, String advice,
                                       List<Map<String, String>> helplines) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("urgency", urgency);
        r.put("specialty", specialty);
        r.put("advice", advice);
        r.put("helplines", helplines);
        r.put("disclaimer", DISCLAIMER);
        return r;
    }
}