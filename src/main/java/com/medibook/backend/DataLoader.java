package com.medibook.backend;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final DoctorRepository repo;

    public DataLoader(DoctorRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            repo.save(new Doctor("Dr. Ananya Sen", "General Physician", 12, 400, 10, "101"));
            repo.save(new Doctor("Dr. Rahul Mehta", "Cardiologist", 15, 900, 20, "204"));
            repo.save(new Doctor("Dr. Priya Das", "Dermatologist", 8, 600, 12, "112"));
            repo.save(new Doctor("Dr. Imran Khan", "Orthopedic", 10, 700, 15, "305"));
            repo.save(new Doctor("Dr. Sneha Rao", "Pediatrician", 9, 500, 12, "108"));
            repo.save(new Doctor("Dr. Arjun Nair", "ENT Specialist", 7, 550, 10, "210"));
        }
    }
}