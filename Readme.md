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
- AI symptom checker (Gemini) with emergency helplines
- AI report reader for prescriptions and lab reports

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
- POST /api/symptoms/check
- POST /api/prescriptions/explain

## How to run
1. Install Java 17 or newer
2. Run: ./mvnw spring-boot:run
3. Open http://localhost:8080
4. Create a MySQL database named medibook before running
5. Set the GEMINI_API_KEY environment variable before running

## Roadmap
- AI symptom checker using Gemini 

## Screenshots

![Home page](screenshots/home.png)
![Doctor page](screenshots/doctor.png)
![Appointments page](screenshots/appointments.png)
![Live queue](screenshots/live-queue.png)
![AI symptom checker](screenshots/symptom-checker.png)
![Report reader page](screenshots/report-reader.png)
