package com.careconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "elder_profiles")
public class ElderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "family_user_id", nullable = false)
    private User familyUser;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false)
    private int age;

    @Column(length = 255)
    private String mobilityNotes;

    @Column(length = 500)
    private String medicalConditions;

    @Column(nullable = false, length = 30)
    private String emergencyContact;

    @Column(nullable = false, length = 300)
    private String homeAddress;

    public Long getId() { return id; }
    public User getFamilyUser() { return familyUser; }
    public void setFamilyUser(User familyUser) { this.familyUser = familyUser; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getMobilityNotes() { return mobilityNotes; }
    public void setMobilityNotes(String mobilityNotes) { this.mobilityNotes = mobilityNotes; }
    public String getMedicalConditions() { return medicalConditions; }
    public void setMedicalConditions(String medicalConditions) { this.medicalConditions = medicalConditions; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getHomeAddress() { return homeAddress; }
    public void setHomeAddress(String homeAddress) { this.homeAddress = homeAddress; }
}
