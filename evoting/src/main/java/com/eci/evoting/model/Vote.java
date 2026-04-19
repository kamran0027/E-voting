package com.eci.evoting.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "votes",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"voter_id", "election_id"}) // one vote per election
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voter_id", nullable = false)
    private User voter;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "nomination_id", nullable = false)
    private Nomination candidate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "constituency_id", nullable = false)
    private Constituency constituency;

    @OneToOne
    @JoinColumn(name = "token_id", nullable = false)
    private VotingToken token;

    @Column(updatable = false, nullable = false)
    @Builder.Default
    private LocalDateTime votedAt = LocalDateTime.now();

    // Anonymized receipt hash (for voter to verify)
    @Column(unique = true)
    private String receiptHash;
}
