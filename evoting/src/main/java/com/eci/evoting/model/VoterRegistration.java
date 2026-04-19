package com.eci.evoting.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "voter_registrations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoterRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Personal Info
    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    private String gender;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String phone;

    @Column(unique = true, nullable = false)
    private String aadhaarNumber;  // 12-digit masked after verify

    // Address
    @Column(nullable = false)
    private String addressLine1;

    private String addressLine2;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String pincode;

    // Constituency (voter can be in only one)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "constituency_id")
    private Constituency constituency;

    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RegistrationStatus status = RegistrationStatus.PENDING;

    // Linked user (created on approval)
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Voter ID issued after approval
    @Column(unique = true)
    private String voterId;

    // ECI review notes
    @Column(length = 500)
    private String reviewNotes;

    private String reviewedBy;
    private LocalDateTime reviewedAt;

    @Column(updatable = false)
    @Builder.Default
    private LocalDateTime submittedAt = LocalDateTime.now();

    // Document paths (Aadhaar photo, etc.)
    private String documentPath;

    public enum RegistrationStatus {
        PENDING, APPROVED, REJECTED
    }
}
