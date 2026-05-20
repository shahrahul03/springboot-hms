package com.hms.entity;

import jakarta.persistence.*;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "doctors")
@SQLDelete(sql = "UPDATE doctors SET is_active = false WHERE id=?")
@SQLRestriction("is_active=true")
public class Doctor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Column(nullable = false)
    private String name;

    private String specialization;

    private String availableDays;   // e.g. "Mon, Wed, Fri"

    private Double fees;

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL)
    private List<Appointment> appointments;

    // ── Constructors ──────────────────────────────────────
    public Doctor() {}

    public Doctor(User user, String name, String specialization, String availableDays, Double fees) {
        this.user = user;
        this.name = name;
        this.specialization = specialization;
        this.availableDays = availableDays;
        this.fees = fees;
    }

    // ── Getters & Setters ─────────────────────────────────
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getAvailableDays() { return availableDays; }
    public void setAvailableDays(String availableDays) { this.availableDays = availableDays; }

    public Double getFees() { return fees; }
    public void setFees(Double fees) { this.fees = fees; }

    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }
}
