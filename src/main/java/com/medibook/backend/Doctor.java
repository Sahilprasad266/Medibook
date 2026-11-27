package com.medibook.backend;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String specialization;
    private int experience;
    private int fee;
    private int avgMinutes;
    private String room;

    public Doctor() {}

    public Doctor(String name, String specialization, int experience,
                  int fee, int avgMinutes, String room) {
        this.name = name;
        this.specialization = specialization;
        this.experience = experience;
        this.fee = fee;
        this.avgMinutes = avgMinutes;
        this.room = room;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public int getExperience() { return experience; }
    public int getFee() { return fee; }
    public int getAvgMinutes() { return avgMinutes; }
    public String getRoom() { return room; }
}