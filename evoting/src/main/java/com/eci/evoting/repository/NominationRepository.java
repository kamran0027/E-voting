package com.eci.evoting.repository;

import com.eci.evoting.model.Nomination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NominationRepository extends JpaRepository<Nomination, Long> {
    List<Nomination> findByStatus(Nomination.NominationStatus status);
    List<Nomination> findByConstituencyIdAndStatus(Long constituencyId, Nomination.NominationStatus status);
    List<Nomination> findByElectionIdAndStatus(Long electionId, Nomination.NominationStatus status);
    List<Nomination> findByElectionIdAndConstituencyIdAndStatus(Long electionId, Long constituencyId, Nomination.NominationStatus status);
    Optional<Nomination> findByEmail(String email);
    boolean existsByEmailAndElectionId(String email, Long electionId);
    long countByStatus(Nomination.NominationStatus status);

    @Query("SELECT n FROM Nomination n WHERE n.election.id = :electionId AND n.constituency.id = :cid AND n.status = 'APPROVED'")
    List<Nomination> findApprovedCandidates(@Param("electionId") Long electionId, @Param("cid") Long constituencyId);

    @Query("SELECT n.partyName, COUNT(v) FROM Vote v JOIN v.candidate n WHERE v.election.id = :electionId GROUP BY n.partyName ORDER BY COUNT(v) DESC")
    List<Object[]> findPartyWiseResults(@Param("electionId") Long electionId);
}
