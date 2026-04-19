package com.eci.evoting.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "nominations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Nomination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Contestant personal info
    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Column(unique = true, nullable = false)
    private String aadhaarNumber;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String partyName;

    private String partySymbol;  // file path

    @Column(nullable = false)
    private String partyAffiliation;  // INDEPENDENT, PARTY_NAME

    @Column(length = 1000)
    private String manifesto;

    private String photoPath;

    // Constituency and election link
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "constituency_id", nullable = false)
    private Constituency constituency;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private NominationStatus status = NominationStatus.PENDING;

    @Column(length = 500)
    private String reviewNotes;

    private String reviewedBy;
    private LocalDateTime reviewedAt;

    @Column(updatable = false)
    @Builder.Default
    private LocalDateTime submittedAt = LocalDateTime.now();

    // Serial number assigned by ECI after approval
    @Column(unique = true)
    private String serialNumber;

    public enum NominationStatus {
        PENDING, APPROVED, REJECTED, WITHDRAWN
    }
}
