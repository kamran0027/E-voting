package com.eci.evoting.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "constituencies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Constituency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String state;

    private String district;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private String constituencyType;  // LOK_SABHA, VIDHAN_SABHA, etc.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id")
    private Election election;

    @OneToMany(mappedBy = "constituency", cascade = CascadeType.ALL)
    @Builder.Default
    private List<VoterRegistration> voters = new ArrayList<>();

    @OneToMany(mappedBy = "constituency", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Nomination> nominations = new ArrayList<>();
}
