# MediBook

A patient-focused healthcare appointment platform with a live queue.

## Tech stack
- Java 17, Spring Boot, Spring Data JPA
- MySQL database (Spring Data JPA)
- HTML, CSS, JavaScript frontend

## Features
- Browse doctors by specialty
- Book and cancel appointments with a token number
- Live queue with estimated waiting time

## API endpoints
- GET /api/doctors
- GET /api/doctors/{id}
- POST /api/appointments
- GET /api/appointments?patientName=
- PUT /api/appointments/{id}/cancel
- GET /api/queue/{doctorId}
- PUT /api/queue/{doctorId}/next
- POST /api/auth/register
- POST /api/auth/login

## How to run
1. Install Java 17 or newer
2. Run: ./mvnw spring-boot:run
3. Open http://localhost:8080
4. Create a MySQL database named medibook before running

## Roadmap
- AI symptom checker using Gemini 