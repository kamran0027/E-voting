package com.eci.evoting.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "elections")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Election {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String electionName;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private LocalDateTime endDateTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ElectionStatus status = ElectionStatus.UPCOMING;

    @Column(nullable = false)
    private String electionType;  // GENERAL, STATE, BY_ELECTION, etc.

    // Tokens issued flag
    @Builder.Default
    private boolean tokensIssued = false;

    // Results declared flag
    @Builder.Default
    private boolean resultsDeclared = false;

    @Column(updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private String createdBy;

    @OneToMany(mappedBy = "election", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Constituency> constituencies = new ArrayList<>();

    public enum ElectionStatus {
        UPCOMING, NOMINATION_OPEN, NOMINATION_CLOSED, ACTIVE, COMPLETED, CANCELLED
    }

    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return status == ElectionStatus.ACTIVE
                || ( now.isAfter(startDateTime)
                && now.isBefore(endDateTime));
    }

    public boolean isNominationOpen() {
        return status == ElectionStatus.NOMINATION_OPEN;
    }
}
