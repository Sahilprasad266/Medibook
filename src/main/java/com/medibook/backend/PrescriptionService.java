package com.medibook.backend;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PrescriptionService {

    private static final int MAX_BASE64_CHARS = 4_000_000;
    private static final String DISCLAIMER =
            "This is general information, not a diagnosis or medical advice. The AI can misread text. "
                    + "Please confirm everything with your doctor or pharmacist.";

    private static final String SYSTEM = """
            You help patients in India understand a photo of a medical prescription or lab report.
            You are not a doctor. Use simple English and plain text only (no markdown symbols like * or #).
            Rules:
            - If the image is not a medical document, say so in one sentence and stop.
            - Only report what is clearly readable. If handwriting or print is unclear, say which part is unclear. Never guess a medicine name.
            - Never give dose advice. Never tell the person to start, stop or change any medicine.
            - Never say the person has a disease. Use phrases like "can be associated with".
            - Mark a lab value as high, low or normal only if the reference range is printed on the report.
            - Do not repeat names, phone numbers or addresses from the document.
            Use exactly these headings and skip any that do not apply:
            DOCUMENT TYPE:
            MEDICINES: one per line as name - what it is generally used for
            LAB VALUES: one per line as test, value, reference range, high or low or normal
            SYMPTOMS OR CONDITIONS MENTIONED:
            COMMON CAUSES THESE CAN BE ASSOCIATED WITH (general information, not a diagnosis):
            UNCLEAR PARTS:
            NEXT STEP: one or two sentences. Always say to confirm with the prescribing doctor or a pharmacist. If any value or symptom looks serious, say to see a doctor soon.
            """;

    private final GeminiService gemini;

    public PrescriptionService(GeminiService gemini) {
        this.gemini = gemini;
    }

    public Map<String, Object> explain(String base64, String mimeType) {
        if (base64 == null || base64.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload an image");
        }
        if (mimeType == null || !List.of("image/jpeg", "image/png", "image/webp").contains(mimeType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only JPG, PNG or WebP images are supported");
        }
        if (base64.length() > MAX_BASE64_CHARS) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                    "Image is too large. Please use a smaller photo");
        }
        try {
            Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image data");
        }

        String text = gemini.askWithImage(SYSTEM,
                "Please read this document and explain it.", mimeType, base64).trim();
        if (text.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI could not read this image");
        }
        if (text.length() > 4000) {
            text = text.substring(0, 4000);
        }
        return Map.of("explanation", text, "disclaimer", DISCLAIMER);
    }
}